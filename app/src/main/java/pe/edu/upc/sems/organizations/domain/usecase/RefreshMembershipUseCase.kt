package pe.edu.upc.sems.organizations.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.first
import pe.edu.upc.sems.organizations.domain.model.OrganizationAccess
import pe.edu.upc.sems.organizations.domain.repository.OrganizationRepository
import pe.edu.upc.sems.shared.network.ApiResult
import pe.edu.upc.sems.shared.session.SelectedSite
import pe.edu.upc.sems.shared.session.SessionManager
import pe.edu.upc.sems.shared.session.SessionMembership

/**
 * Loads the user's organization and role and caches them in the session (drawer header, role-based menu).
 * Called after login, at startup and after creating the organization. On a network error the cached
 * membership is kept, so the menu does not change while offline or while Render wakes up.
 */
class RefreshMembershipUseCase @Inject constructor(
    private val repository: OrganizationRepository,
    private val sessionManager: SessionManager,
) {
    suspend operator fun invoke(): ApiResult<OrganizationAccess?> {
        val userId = sessionManager.session.first()?.user?.userId ?: return ApiResult.Success(null)
        val result = repository.getMyOrganization(userId)
        if (result is ApiResult.Success) {
            sessionManager.saveMembership(result.data?.toSessionMembership())
            result.data?.let { elegirLocalSiFalta(it) }
        }
        return result
    }

    /**
     * Tras iniciar sesion no habia local elegido y el Resumen pedia seleccionar uno, aunque la cuenta
     * tuviera un solo local (H-05). Se elige el del rol del usuario o, si abarca toda la organizacion,
     * el primero; quien tenga varios lo cambia despues desde Locales.
     */
    private suspend fun elegirLocalSiFalta(access: OrganizationAccess) {
        if (sessionManager.session.first()?.selectedSite != null) return
        val sitios = (repository.listSites(access.organization.id) as? ApiResult.Success)?.data ?: return
        val sitio = sitios.firstOrNull { it.id == access.siteId } ?: sitios.firstOrNull() ?: return
        sessionManager.selectSite(SelectedSite(access.organization.id, sitio.id, sitio.name))
    }

    private fun OrganizationAccess.toSessionMembership() = SessionMembership(
        organizationId = organization.id,
        organizationName = organization.legalName,
        role = role.name,
        siteId = siteId,
        ownerUserId = ownerUserId,
    )
}
