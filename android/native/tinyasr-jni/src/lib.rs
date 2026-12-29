//! On-device TinyASR v10 Persian streaming, ported from the Jibik native session.
//! JNI only accepts temporary PCM from the Android app; no recordings are persisted.
use jni::objects::{JShortArray, JString};
use jni::sys::jstring;
use jni::JNIEnv;
use tinyasr::{Models, Word, Session, Options, Event};
use jni::objects::JObject;
use std::cell::RefCell;

// Cache per dedicated inference thread; never share mutable model state across threads.
thread_local! {
    static MODEL_CACHE: RefCell<Option<(String, String, Models)>> = RefCell::new(None);
}

fn append_words(out: &mut String, words: Vec<Word>) {
    for word in words {
        if !word.join && !out.is_empty() && !out.ends_with('\n') {
            out.push(' ');
        }
        out.push_str(&word.text);
    }
}

fn stream_recognise(env: &mut JNIEnv, model: JString, vad: JString, bridge: JObject) -> Result<String, String> {
    let model_path: String = env.get_string(&model).map_err(|e| e.to_string())?.into();
    let vad_path: String = env.get_string(&vad).map_err(|e| e.to_string())?.into();
    MODEL_CACHE.with(|cache| {
        let mut cached = cache.borrow_mut();
        if !cached.as_ref().is_some_and(|(m,v,_)| m == &model_path && v == &vad_path) {
            let mut models = Models::load_file(&model_path, &vad_path).map_err(str::to_string)?;
            models.set_threads(2);
            *cached = Some((model_path, vad_path, models));
        }
        let models = &cached.as_ref().ok_or("model unavailable")?.2;
        let mut session = Session::new(models, "fa", Options { low_cpu: true, ..Options::default() })?;
        env.call_method(&bridge, "ready", "()V", &[]).map_err(|e| e.to_string())?;
        let mut committed = String::new();
        let mut partial = String::new();
        let mut total = 0usize;
        loop {
            if env.call_method(&bridge, "isCancelled", "()Z", &[]).and_then(|v| v.z()).map_err(|e| e.to_string())? { return Ok(String::new()); }
            let obj = env.call_method(&bridge, "nextChunk", "()[S", &[]).and_then(|v| v.l()).map_err(|e| e.to_string())?;
            let arr = JShortArray::from(obj);
            let n = env.get_array_length(&arr).map_err(|e| e.to_string())? as usize;
            if n == 0 { env.delete_local_ref(arr).map_err(|e| e.to_string())?; break; }
            total += n;
            if total > 480_000 { return Err("audio limit exceeded".into()); }
            let mut pcm = vec![0i16; n];
            env.get_short_array_region(&arr, 0, &mut pcm).map_err(|e| e.to_string())?;
            env.delete_local_ref(arr).map_err(|e| e.to_string())?;
            let floats: Vec<f32> = pcm.iter().map(|s| *s as f32 / 32768.0).collect();
            let events = session.push(&floats);
            if events.is_empty() { continue; }
            for event in events {
                match event {
                    Event::Commit(words) => { append_words(&mut committed, words); partial.clear(); }
                    Event::Replace(words) => { committed.clear(); append_words(&mut committed, words); partial.clear(); }
                    Event::Partial { open, tail } => { partial.clear(); append_words(&mut partial, open); append_words(&mut partial, tail); }
                    _ => {}
                }
            }
            let shown = format!("{} {}", committed, partial);
            let value = env.new_string(shown.trim()).map_err(|e| e.to_string())?;
            env.call_method(&bridge, "publish", "(Ljava/lang/String;)V", &[jni::objects::JValue::Object(value.as_ref())]).map_err(|e| e.to_string())?;
            env.delete_local_ref(value).map_err(|e| e.to_string())?;
        }
        if env.call_method(&bridge, "isCancelled", "()Z", &[]).and_then(|v| v.z()).map_err(|e| e.to_string())? { return Ok(String::new()); }
        for event in session.finish() {
            match event {
                Event::Commit(words) => { append_words(&mut committed, words); partial.clear(); },
                Event::Replace(words) => { committed.clear(); append_words(&mut committed, words); partial.clear(); }
                _ => {}
            }
        }
        Ok(if committed.trim().is_empty() { partial.trim().to_owned() } else { committed.trim().to_owned() })
    })
}

#[no_mangle]
pub extern "system" fn Java_ir_divarfiling_mobile_feature_ai_voice_TinyAsrNative_stream(
    mut env: JNIEnv, _instance: JObject, model: JString, vad: JString, bridge: JObject,
) -> jstring {
    let output = stream_recognise(&mut env, model, vad, bridge)
        .unwrap_or_else(|e| format!("TINYASR_ERROR:{}", e));
    env.new_string(output).map(|v| v.into_raw()).unwrap_or(std::ptr::null_mut())
}
