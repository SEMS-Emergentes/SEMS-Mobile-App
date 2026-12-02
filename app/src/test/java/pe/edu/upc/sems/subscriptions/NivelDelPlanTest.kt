package pe.edu.upc.sems.subscriptions

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import pe.edu.upc.sems.shared.network.ApiResult
import pe.edu.upc.sems.subscriptions.data.remote.PlanDto
import pe.edu.upc.sems.subscriptions.data.remote.PurchaseRequestDto
import pe.edu.upc.sems.subscriptions.data.remote.PurchaseResponseDto
import pe.edu.upc.sems.subscriptions.data.remote.SubscriptionDto
import pe.edu.upc.sems.subscriptions.data.remote.SubscriptionService
import pe.edu.upc.sems.subscriptions.data.repository.SubscriptionRepositoryImpl
import pe.edu.upc.sems.subscriptions.domain.model.PlanTier

class NivelDelPlanTest {

    private val catalogo = listOf(PlanDto("p-starter", "Starter", 0.0), PlanDto("p-business", "Business", 149.0))

    private fun repositorio(suscripciones: List<SubscriptionDto>) = SubscriptionRepositoryImpl(
        object : SubscriptionService {
            override suspend fun listPlans() = catalogo
            override suspend fun listSubscriptions(userId: String) = suscripciones
            override suspend fun purchase(body: PurchaseRequestDto): PurchaseResponseDto = error("no se usa")
        },
    )

    @Test
    fun `un plan de pago cancelado ya no da acceso`() = runBlocking {
        val tier = repositorio(listOf(SubscriptionDto("s1", "p-business", "CANCELLED"))).currentTier("u1")

        assertEquals(ApiResult.Success(PlanTier.STARTER), tier)
    }

    @Test
    fun `un plan de pago activo da su nivel`() = runBlocking {
        val tier = repositorio(
            listOf(SubscriptionDto("s0", "p-starter", "CANCELLED"), SubscriptionDto("s1", "p-business", "ACTIVE")),
        ).currentTier("u1")

        assertEquals(ApiResult.Success(PlanTier.BUSINESS), tier)
    }
}
