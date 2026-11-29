package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.insights.*
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class OpportunityRadarContractTest {
    @Test fun decodesIndependentViewsAndNullPeers() {
        val raw = """{"metric":"price_per_sqm","population":10,"actionable":8,"excluded_health":2,"candidate_count":3,"counts":{"owner":2,"extreme":1},"views":{"owner":[{"listing_id":1,"url":"/workspace/listing/1/","title":"test","city":"تهران","neighborhood":"ونک","asking_metric":100,"peer_median":null,"peer_count":0,"asking_total":1000,"advertiser_signal":"genuine_personal","health":"unknown","score":15,"components":{"price":0,"owner":15,"drop":0,"health":0},"reasons":["likely_owner","insufficient_peers"],"flags":{"owner":true}}]},"competition":{"groups":[],"eligible_groups":0,"minimum_group":10,"basis":"cleaned_actionable_asking_ads"},"methodology":{"min_peers":5,"area_band_ratio":1.25,"result_limit":120,"score_basis":"follow_up_priority_not_valuation","peer_basis":"same_city_neighborhood_verified_type_area_band_excluding_subject","weights":{"price":60,"owner":15,"drop":15,"health":10}}}"""
        val r=Json.decodeFromString<OpportunityRadarV2>(raw)
        assertEquals(3,radarViewCount(r,"all"))
        assertEquals(2,radarViewCount(r,"owner"))
        assertNull(r.views.getValue("owner").single().peerMedian)
        assertNull(radarViewCount(r,"below"))
        assertEquals("مالک احتمالی",radarReason("likely_owner"))
    }
    @Test fun competitionPreservesUnknownPopulation() {
        val g=CompetitionGroupV2("تهران","ونک",10,2,1,3,4,30.0,30.0)
        assertTrue(competitionValid(g))
        assertFalse(competitionValid(g.copy(other=0)))
        assertFalse(competitionValid(g.copy(ownerShare=Double.NaN)))
    }
}
