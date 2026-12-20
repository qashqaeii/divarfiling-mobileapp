package ir.divarfiling.mobile.feature.contracts

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContractWizardChoiceParsingTest {
    private fun json(raw: String) = Json.parseToJsonElement(raw).jsonObject

    @Test fun mixedStringAndObjectChoices() {
        val choices = json("""{"party_roles":["seller",{"value":"buyer","label":"خریدار"}]}""")
        assertEquals(listOf(WizardChoiceOption("seller", "seller"), WizardChoiceOption("buyer", "خریدار")),
            choices.labeledOptions("party_roles"))
        assertEquals(listOf("seller", "buyer"), choices.choiceValues("party_roles"))
    }

    @Test fun malformedChoiceMetadata() {
        val choices = json("""{"party_roles":[null,[],{},{"value":{}},{"value":"buyer","label":[]}],"property":[]}""")
        assertEquals(listOf(WizardChoiceOption("buyer", "buyer")), choices.labeledOptions("party_roles"))
        assertTrue(choices.propertyChoices("x").isEmpty())
        assertTrue(json("""{"party_roles":{}}""").labeledOptions("party_roles").isEmpty())
    }

    @Test fun propertyChoicesPreserveWireValue() {
        val choices = json("""{"property":{"usage":["residential",{"value":"office","label":"اداری"}]}}""")
        assertEquals(listOf("residential", "office"), choices.propertyChoices("usage"))
    }

    @Test fun savedOptionalCodesAcceptObjectsAndStrings() {
        val wizard = json("""{"clause_optional":["a",{"code":"b"}]}""")
        assertEquals(setOf("a", "b"), clausesFromWizard(wizard).selectedOptionalCodes)
    }

    @Test fun malformedClausePresentation() {
        val ui = json("""{"clause_sections":[null,{"cards":[null,{"type":"optional_clause","enabled":true,"clause_code":"c"},{"type":"optional_clause","enabled":{},"clause_code":"d"}]}]}""")
        assertEquals(setOf("c"), optionalCodesFromClauseSections(ui))
        assertNull(clauseSectionsFromUi(json("""{"clause_sections":{}}""")))
    }
}
