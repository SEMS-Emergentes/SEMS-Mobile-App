package pe.edu.upc.sems.shared.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Un miembro invitado consulta con el id del titular y su papel decide que puede tocar. */
class MiembroDeLaOrganizacionTest {

    private fun sesion(role: String?, owner: String?) = Session(
        tokens = AuthTokens("t", "r"),
        user = SessionUser("yo", "yo@energix.pe", null, setOf("STAFF"), null),
        selectedSite = null,
        membership = role?.let { SessionMembership("org", "Org", it, null, owner) },
    )

    @Test
    fun `un miembro consulta con el id del titular`() {
        assertEquals("titular", sesion("OPERATOR", "titular").dataUserId)
    }

    @Test
    fun `sin titular conocido o sin organizacion se usa el propio id`() {
        assertEquals("yo", sesion("ORG_ADMIN", null).dataUserId)
        assertEquals("yo", sesion(null, null).dataUserId)
    }

    @Test
    fun `solo el operador queda en modo consulta`() {
        assertFalse(sesion("OPERATOR", "titular").canManage)
        assertTrue(sesion("SUPERVISOR", "titular").canManage)
        assertTrue(sesion("ORG_ADMIN", "yo").canManage)
        assertTrue(sesion(null, null).canManage)
    }
}
