package pe.edu.upc.sems.shared.session

/** Logged-in state persisted between app launches. */
data class Session(
    val tokens: AuthTokens,
    val user: SessionUser,
    /** Site the user is working on; null until one is chosen. Sent with site-scoped queries. */
    val selectedSite: SelectedSite?,
    /** Organization and role of the user; null until loaded or when the user has no organization yet. */
    val membership: SessionMembership? = null,
)

/** JWT pair returned by `POST /auth/login` and `POST /auth/refresh`. */
data class AuthTokens(
    val token: String,
    val refreshToken: String,
)

/** User data returned by the login. */
data class SessionUser(
    val userId: String,
    val emailAddress: String,
    val fullName: String?,
    /** Account roles from IAM. Menu permissions come from organization memberships, not from here. */
    val roles: Set<String>,
    /** Raw IAM value (`RETAIL_CHAIN` | `INDEPENDENT`); the iam context maps it to its own type. */
    val segment: String?,
)

/**
 * The user's membership in their organization (GET /users/{id}/organizations), cached so the drawer
 * and the role-based menu are ready at startup. Raw backend values: the organizations context maps them.
 */
data class SessionMembership(
    val organizationId: String,
    val organizationName: String,
    /** MembershipRole: ORG_ADMIN, SUPERVISOR or OPERATOR. */
    val role: String,
    /** Site the membership is tied to; null means the whole organization. */
    val siteId: String?,
    /** Titular de los datos de la organizacion; null en sesiones guardadas antes de conocerlo. */
    val ownerUserId: String? = null,
)

/**
 * Id con el que se consultan los datos: el del titular de la organizacion. Los medidores, lecturas y
 * equipos se guardan a su nombre, y un miembro invitado que consultaba con su propio id veia todo vacio.
 */
val Session.dataUserId: String
    get() = membership?.ownerUserId ?: user.userId

/** Si el papel permite modificar (ORG_ADMIN o SUPERVISOR). Sin organizacion aun, es quien la va a crear. */
val Session.canManage: Boolean
    get() = membership == null || membership.role == "ORG_ADMIN" || membership.role == "SUPERVISOR"

/** Site chosen in the site selector. The name is cached to always show "which site am I in" right away. */
data class SelectedSite(
    val organizationId: String,
    val siteId: String,
    val siteName: String,
)
