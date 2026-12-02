package com.example

import com.example.data.ai.AiQuotaDecision
import com.example.data.ai.FirebaseGeminiAiService
import com.example.data.model.PlanTier
import com.example.data.model.SocialPlatformRegistry
import com.example.data.model.Workspace
import com.example.data.model.WorkspaceRole
import com.example.ui.l10n.PublifyL10n
import com.example.ui.theme.PublifyThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PublifyBusinessLogicTest {

    @Test
    fun `pro tier supports 1 owner plus 6 invited members for 7 total`() {
        assertEquals(7, PlanTier.PRO.maxMembers)
        assertEquals(1, PlanTier.FREE.maxMembers)
        assertEquals(25, PlanTier.BUSINESS.maxMembers)
        assertFalse(PlanTier.FREE.adFree)
        assertTrue(PlanTier.PRO.adFree)
    }

    @Test
    fun `owner role holds all permissions across workspace`() {
        assertTrue(WorkspaceRole.OWNER.canApprove)
        assertTrue(WorkspaceRole.OWNER.canPublish)
        assertTrue(WorkspaceRole.OWNER.canManageMembers)
        assertTrue(WorkspaceRole.OWNER.canManageBilling)
        assertFalse(WorkspaceRole.EDITOR.canPublish)
        assertFalse(WorkspaceRole.EDITOR.canApprove)
        assertTrue(WorkspaceRole.PUBLISHER.canPublish)
        assertFalse(WorkspaceRole.ANALYST.canApprove)
    }

    @Test
    fun `social platform registry covers all 11 prd platforms`() {
        val names = SocialPlatformRegistry.allPlatforms.map { it.name }.toSet()
        assertEquals(11, names.size)
        val expected = setOf(
            "Instagram", "Facebook", "TikTok", "YouTube", "X",
            "Threads", "LinkedIn", "Pinterest", "Telegram", "WhatsApp Business", "Snapchat"
        )
        assertEquals(expected, names)
    }

    @Test
    fun `localization provides all 9 prd languages`() {
        val codes = PublifyL10n.supportedLanguages.map { it.code }.toSet()
        assertEquals(setOf("en", "id", "es", "pt", "fr", "de", "ja", "ko", "zh"), codes)
        codes.forEach { code ->
            val strings = PublifyL10n.strings(code)
            assertEquals("Publify", strings.appName)
            assertTrue(strings.readOnlyInboxNotice.isNotBlank())
        }
    }

    @Test
    fun `theme presets contain 10 curated themes starting with ocean blue`() {
        assertEquals(10, PublifyThemes.presets.size)
        assertEquals("ocean_blue", PublifyThemes.presets.first().id)
    }

    @Test
    fun `ai quota blocks free model when exhausted without silent paid fallback`() {
        val service = FirebaseGeminiAiService()
        val exhaustedFreeWs = Workspace(
            id = "ws_1",
            planTier = PlanTier.FREE.name,
            aiQuotaUsed = 20,
            aiQuotaLimit = 20,
            paygEnabled = true,
            paygCapIdr = 500_000,
            paygSpentIdr = 0
        )
        val decision = service.evaluateQuota(exhaustedFreeWs, preferPaidModel = false)
        assertTrue(decision is AiQuotaDecision.Blocked)
    }

    @Test
    fun `ai payg blocks when disabled or monthly cap reached`() {
        val service = FirebaseGeminiAiService()
        val disabledPaygWs = Workspace(
            id = "ws_2",
            planTier = PlanTier.BUSINESS.name,
            aiQuotaUsed = 500,
            aiQuotaLimit = 500,
            paygEnabled = false,
            paygCapIdr = 250_000,
            paygSpentIdr = 0
        )
        assertTrue(service.evaluateQuota(disabledPaygWs, preferPaidModel = true) is AiQuotaDecision.Blocked)

        val cappedPaygWs = disabledPaygWs.copy(
            paygEnabled = true,
            paygCapIdr = 10_000,
            paygSpentIdr = 9_800
        )
        assertTrue(service.evaluateQuota(cappedPaygWs, preferPaidModel = true) is AiQuotaDecision.Blocked)

        val allowedPaygWs = disabledPaygWs.copy(
            paygEnabled = true,
            paygCapIdr = 100_000,
            paygSpentIdr = 5_000
        )
        val allowed = service.evaluateQuota(allowedPaygWs, preferPaidModel = true)
        assertTrue(allowed is AiQuotaDecision.Allowed)
        assertTrue((allowed as AiQuotaDecision.Allowed).isPaidPayg)
    }
}
