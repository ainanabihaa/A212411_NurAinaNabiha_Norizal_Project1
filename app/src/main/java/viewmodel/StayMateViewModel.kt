
package com.example.a212411_nurainanabiha_norizal_Project1.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

import com.example.a212411_nurainanabiha_norizal_Project1.data.*


// Rental enquiry visible to the house representative
data class OwnerRentalEnquiry(
    val rentalId: Int,
    val studentUsername: String,
    val messages: List<ChatMessage>
)


class StayMateViewModel : ViewModel() {

    // =====================================
    // RENTAL LISTINGS
    // =====================================

    var rentals by mutableStateOf<List<Rental>>(rentalList)
        private set

    // =====================================
    // CURRENT USER
    // =====================================

    var userName by mutableStateOf("Guest")
        private set

    // =====================================
    // WISHLIST
    // =====================================

    private var favoritesByUser by mutableStateOf<
            Map<String, Set<Int>>
            >(emptyMap())

    val favoriteRentalIds: Set<Int>
        get() = favoritesByUser[userName.lowercase()]
            ?: emptySet()

    // =====================================
    // CHAT HISTORY
    // Key = student username + rental ID
    // =====================================

    var chatHistory by mutableStateOf<
            Map<Pair<String, Int>, List<ChatMessage>>
            >(emptyMap())
        private set

    // =====================================
    // TENANT INVITATIONS
    // =====================================

    var invitations by mutableStateOf<List<TenantInvitation>>(
        emptyList()
    )
        private set

    // =====================================
    // TENANT LEAVE REQUESTS (NEW)
    // =====================================

    var leaveRequests by mutableStateOf<List<TenantLeaveRequest>>(
        emptyList()
    )
        private set

    // =====================================
    // DEMO ACCOUNTS
    // =====================================

    private val demoUsernames: List<String>
        get() = (
                listOf(
                    "Aina",
                    "Nurin",
                    "Sarah",
                    "Adam",
                    "missaisyah",
                    "anitamah",
                    "ahmadhamdan",
                    "ojiedaud"
                ) +
                        rentalList.map { it.posterName } +
                        rentalList.flatMap { rental ->
                            rental.rooms.flatMap { room ->
                                room.occupantUsernames
                            }
                        }
                ).distinctBy { it.lowercase() }

    // Demo tenancy categories
    private fun demoTenantPreference(
        username: String
    ): String? {

        return when (username.lowercase()) {

            "aina", "nurin", "sarah",
            "missaisyah", "anitamah" -> "Female Only"

            "adam", "ahmadhamdan",
            "ojiedaud" -> "Male Only"

            else -> rentalList.firstOrNull { rental ->
                rental.rooms.any { room ->
                    room.occupantUsernames.any {
                        it.equals(username, ignoreCase = true)
                    }
                }
            }?.tenantPreference
        }
    }

    // =====================================
    // LOGIN
    // =====================================

    fun login(
        username: String,
        password: String
    ): Boolean {

        val matchedUsername = demoUsernames.firstOrNull {
            it.equals(username.trim(), ignoreCase = true)
        } ?: return false

        val validPassword =
            if (matchedUsername.equals("Aina", true)) {
                password == "aina123"
            } else {
                password == "demo123"
            }

        if (!validPassword) return false

        userName = matchedUsername
        return true
    }

    // =====================================
    // LOGOUT
    // =====================================

    fun logout() {
        userName = "Guest"
    }

    // =====================================
    // WISHLIST
    // =====================================

    fun isFavorite(rentalId: Int): Boolean {
        return rentalId in favoriteRentalIds
    }

    fun toggleFavorite(rentalId: Int) {

        if (
            userName == "Guest" ||
            getRental(rentalId) == null
        ) {
            return
        }

        val account = userName.lowercase()

        val current = favoritesByUser[account]
            ?: emptySet()

        val updated =
            if (rentalId in current) {
                current - rentalId
            } else {
                current + rentalId
            }

        favoritesByUser = favoritesByUser +
                (account to updated)
    }

    // =====================================
    // RENTAL MANAGEMENT
    // =====================================

    fun getRental(rentalId: Int): Rental? {
        return rentals.find { it.id == rentalId }
    }

    fun getNextRentalId(): Int {
        return (rentals.maxOfOrNull { it.id } ?: 0) + 1
    }

    fun addRental(rental: Rental): Boolean {

        if (userName == "Guest") return false

        if (!rental.posterName.equals(userName, true)) {
            return false
        }

        if (rentals.any { it.id == rental.id }) {
            return false
        }

        if (
            rental.name.isBlank() ||
            rental.locationRange.isBlank() ||
            rental.rooms.isEmpty()
        ) {
            return false
        }

        // Occupants must join through accepted invitations.
        if (rental.rooms.any {
                it.capacity < 1 ||
                        it.occupantUsernames.isNotEmpty()
            }) {
            return false
        }

        rentals = rentals + rental
        return true
    }

    // =====================================
    // ACTIVE MY STAY
    // =====================================

    fun getActiveStay(
        username: String
    ): Pair<Rental, Room>? {

        for (rental in rentals) {
            for (room in rental.rooms) {

                val found = room.occupantUsernames.any {
                    it.equals(username, ignoreCase = true)
                }

                if (found) {
                    return rental to room
                }
            }
        }

        return null
    }

    // =====================================
    // HOUSE REPRESENTATIVE CHECK
    // =====================================

    private fun canManage(rental: Rental): Boolean {

        return userName != "Guest" &&
                rental.posterName.equals(
                    userName,
                    ignoreCase = true
                )
    }

    // =====================================
    // SEND TENANT INVITATION
    // =====================================

    // Returns null on success, error text otherwise.
    fun sendTenantInvitation(
        rentalId: Int,
        roomId: Int,
        recipientInput: String
    ): String? {

        val rental = getRental(rentalId)
            ?: return "Rental not found."

        if (!canManage(rental)) {
            return "Only the house representative can invite tenants."
        }

        val room = rental.rooms.find { it.id == roomId }
            ?: return "Room not found."

        if (room.isFull) {
            return "This room is already full."
        }

        val recipient = demoUsernames.firstOrNull {
            it.equals(recipientInput.trim(), ignoreCase = true)
        } ?: return "Student account not found."

        val activeStay = getActiveStay(recipient)

        if (activeStay != null) {
            return "$recipient already has an active My Stay at " +
                    activeStay.first.name + "."
        }

        if (
            rental.tenantPreference != "Not Specified" &&
            demoTenantPreference(recipient) != rental.tenantPreference
        ) {
            return "Student does not match the rental's tenant preference."
        }

        val duplicate = invitations.any {
            it.status == InvitationStatus.PENDING &&
                    it.rentalId == rentalId &&
                    it.recipientUsername.equals(
                        recipient,
                        ignoreCase = true
                    )
        }

        if (duplicate) {
            return "An invitation is already pending for this student."
        }

        val nextId =
            (invitations.maxOfOrNull { it.id } ?: 0) + 1

        invitations = invitations + TenantInvitation(
            id = nextId,
            rentalId = rentalId,
            roomId = roomId,
            senderUsername = userName,
            recipientUsername = recipient,
            status = InvitationStatus.PENDING
        )

        return null
    }

    // =====================================
    // STUDENT PENDING INVITATIONS
    // =====================================

    fun pendingInvitationsForCurrentStudent():
            List<TenantInvitation> {

        if (userName == "Guest") return emptyList()

        return invitations.filter {
            it.status == InvitationStatus.PENDING &&
                    it.recipientUsername.equals(
                        userName,
                        ignoreCase = true
                    )
        }
    }

    // =====================================
    // ROOM PENDING INVITATIONS
    // =====================================

    fun pendingInvitationsForRoom(
        rentalId: Int,
        roomId: Int
    ): List<TenantInvitation> {

        val rental = getRental(rentalId)
            ?: return emptyList()

        if (!canManage(rental)) return emptyList()

        return invitations.filter {
            it.rentalId == rentalId &&
                    it.roomId == roomId &&
                    it.status == InvitationStatus.PENDING
        }
    }

    // =====================================
    // CANCEL INVITATION
    // =====================================

    fun cancelInvitation(invitationId: Int): Boolean {

        val invitation = invitations.find {
            it.id == invitationId
        } ?: return false

        val rental = getRental(invitation.rentalId)
            ?: return false

        if (
            !canManage(rental) ||
            invitation.status != InvitationStatus.PENDING
        ) {
            return false
        }

        invitations = invitations.map {
            if (it.id == invitationId) {
                it.copy(status = InvitationStatus.CANCELLED)
            } else {
                it
            }
        }

        return true
    }

    // =====================================
    // ACCEPT / DECLINE TENANT INVITATION
    // =====================================

    fun respondToInvitation(
        invitationId: Int,
        accept: Boolean
    ): String {

        val invitation = invitations.find {
            it.id == invitationId
        } ?: return "Invitation not found."

        if (
            userName == "Guest" ||
            !invitation.recipientUsername.equals(
                userName,
                ignoreCase = true
            )
        ) {
            return "Only the invited student can respond."
        }

        if (invitation.status != InvitationStatus.PENDING) {
            return "This invitation is no longer pending."
        }

        if (!accept) {

            invitations = invitations.map {
                if (it.id == invitationId) {
                    it.copy(status = InvitationStatus.DECLINED)
                } else {
                    it
                }
            }

            return "Invitation declined."
        }

        // Recheck single active stay.
        if (getActiveStay(userName) != null) {
            return "You already have an active My Stay. " +
                    "Leave your current rental before joining another."
        }

        val rental = getRental(invitation.rentalId)
            ?: return "Rental not found."

        val room = rental.rooms.find {
            it.id == invitation.roomId
        } ?: return "Room not found."

        if (room.isFull) {
            return "This room is now full."
        }

        if (
            rental.tenantPreference != "Not Specified" &&
            demoTenantPreference(userName) != rental.tenantPreference
        ) {
            return "Your account does not match the rental's tenant preference."
        }

        val updatedRooms = rental.rooms.map { currentRoom ->

            if (currentRoom.id == room.id) {
                currentRoom.copy(
                    occupantUsernames =
                        currentRoom.occupantUsernames + userName
                )
            } else {
                currentRoom
            }
        }

        rentals = rentals.map { currentRental ->
            if (currentRental.id == rental.id) {
                currentRental.copy(rooms = updatedRooms)
            } else {
                currentRental
            }
        }

        // Cancel other pending invitations to prevent
        // the same student joining two rentals.
        invitations = invitations.map { current ->

            when {
                current.id == invitationId ->
                    current.copy(status = InvitationStatus.ACCEPTED)

                current.status == InvitationStatus.PENDING &&
                        current.recipientUsername.equals(
                            userName,
                            ignoreCase = true
                        ) ->
                    current.copy(status = InvitationStatus.CANCELLED)

                else -> current
            }
        }

        return "Invitation accepted. ${rental.name}, " +
                "${room.name} is now your My Stay."
    }

    // =====================================
    // INTERNAL OCCUPANT REMOVAL
    // =====================================

    private fun removeOccupantFromRoom(
        rentalId: Int,
        roomId: Int,
        username: String
    ): Boolean {

        val rental = getRental(rentalId)
            ?: return false

        val room = rental.rooms.find {
            it.id == roomId
        } ?: return false

        val exists = room.occupantUsernames.any {
            it.equals(username.trim(), ignoreCase = true)
        }

        if (!exists) return false

        val updatedRooms = rental.rooms.map { currentRoom ->

            if (currentRoom.id == roomId) {
                currentRoom.copy(
                    occupantUsernames =
                        currentRoom.occupantUsernames.filterNot {
                            it.equals(
                                username.trim(),
                                ignoreCase = true
                            )
                        }
                )
            } else {
                currentRoom
            }
        }

        rentals = rentals.map { currentRental ->
            if (currentRental.id == rentalId) {
                currentRental.copy(rooms = updatedRooms)
            } else {
                currentRental
            }
        }

        return true
    }

    // =====================================
    // MANUAL REMOVE OCCUPANT
    // =====================================

    fun removeOccupant(
        rentalId: Int,
        roomId: Int,
        username: String
    ): Boolean {

        val rental = getRental(rentalId)
            ?: return false

        if (!canManage(rental)) return false

        val success = removeOccupantFromRoom(
            rentalId,
            roomId,
            username
        )

        if (!success) return false

        // Cancel pending leave requests because
        // the student is no longer occupying this room.
        leaveRequests = leaveRequests.map { request ->

            if (
                request.rentalId == rentalId &&
                request.roomId == roomId &&
                request.tenantUsername.equals(
                    username.trim(),
                    ignoreCase = true
                ) &&
                request.status == LeaveRequestStatus.PENDING
            ) {
                request.copy(
                    status = LeaveRequestStatus.CANCELLED
                )
            } else {
                request
            }
        }

        return true
    }

    // =====================================
    // PHASE 4 COMPATIBILITY
    // =====================================

    // Existing code can still call addOccupant().
    // This sends an invitation, NOT direct assignment.
    fun addOccupant(
        rentalId: Int,
        roomId: Int,
        username: String
    ): Boolean {

        return sendTenantInvitation(
            rentalId,
            roomId,
            username
        ) == null
    }

    // =====================================
    // REQUEST TO LEAVE (NEW)
    // =====================================

    // Returns null on successful submission.
    fun requestToLeave(): String? {

        if (userName == "Guest") {
            return "Please log in first."
        }

        val activeStay = getActiveStay(userName)
            ?: return "You do not have an active My Stay."

        val rental = activeStay.first
        val room = activeStay.second

        // Only one pending request per active stay.
        val alreadyPending = leaveRequests.any {
            it.tenantUsername.equals(
                userName,
                ignoreCase = true
            ) &&
                    it.rentalId == rental.id &&
                    it.status == LeaveRequestStatus.PENDING
        }

        if (alreadyPending) {
            return "You already have a pending leave request."
        }

        val nextId =
            (leaveRequests.maxOfOrNull { it.id } ?: 0) + 1

        leaveRequests = leaveRequests + TenantLeaveRequest(
            id = nextId,
            rentalId = rental.id,
            roomId = room.id,
            tenantUsername = userName,
            representativeUsername = rental.posterName,
            status = LeaveRequestStatus.PENDING
        )

        return null
    }

    // =====================================
    // CURRENT STUDENT LEAVE REQUESTS (NEW)
    // =====================================

    fun getMyLeaveRequests(): List<TenantLeaveRequest> {

        if (userName == "Guest") return emptyList()

        return leaveRequests.filter {
            it.tenantUsername.equals(
                userName,
                ignoreCase = true
            )
        }.sortedByDescending { it.id }
    }

    fun getMyPendingLeaveRequest(): TenantLeaveRequest? {

        return getMyLeaveRequests().firstOrNull {
            it.status == LeaveRequestStatus.PENDING
        }
    }

    // =====================================
    // CANCEL OWN LEAVE REQUEST (NEW)
    // =====================================

    fun cancelLeaveRequest(requestId: Int): Boolean {

        val request = leaveRequests.find {
            it.id == requestId
        } ?: return false

        if (
            userName == "Guest" ||
            !request.tenantUsername.equals(
                userName,
                ignoreCase = true
            ) ||
            request.status != LeaveRequestStatus.PENDING
        ) {
            return false
        }

        leaveRequests = leaveRequests.map {
            if (it.id == requestId) {
                it.copy(status = LeaveRequestStatus.CANCELLED)
            } else {
                it
            }
        }

        return true
    }

    // =====================================
    // OWNER LEAVE REQUESTS (NEW)
    // =====================================

    fun getOwnerLeaveRequests(
        rentalId: Int
    ): List<TenantLeaveRequest> {

        val rental = getRental(rentalId)
            ?: return emptyList()

        if (!canManage(rental)) return emptyList()

        return leaveRequests.filter {
            it.rentalId == rentalId &&
                    it.representativeUsername.equals(
                        userName,
                        ignoreCase = true
                    )
        }.sortedByDescending { it.id }
    }

    // =====================================
    // OWNER APPROVE / REJECT (NEW)
    // =====================================

    fun respondToLeaveRequest(
        requestId: Int,
        approve: Boolean
    ): String {

        val request = leaveRequests.find {
            it.id == requestId
        } ?: return "Leave request not found."

        val rental = getRental(request.rentalId)
            ?: return "Rental not found."

        if (
            !canManage(rental) ||
            !request.representativeUsername.equals(
                userName,
                ignoreCase = true
            )
        ) {
            return "Only the house representative can respond."
        }

        if (request.status != LeaveRequestStatus.PENDING) {
            return "This request has already been processed."
        }

        // REJECT
        if (!approve) {

            leaveRequests = leaveRequests.map {
                if (it.id == requestId) {
                    it.copy(status = LeaveRequestStatus.REJECTED)
                } else {
                    it
                }
            }

            return "Leave request rejected. The tenant remains assigned."
        }

        // APPROVE
        // Verify tenant is still in the same room.
        val currentStay = getActiveStay(
            request.tenantUsername
        )

        if (
            currentStay == null ||
            currentStay.first.id != request.rentalId ||
            currentStay.second.id != request.roomId
        ) {

            leaveRequests = leaveRequests.map {
                if (it.id == requestId) {
                    it.copy(status = LeaveRequestStatus.CANCELLED)
                } else {
                    it
                }
            }

            return "Tenant is no longer in this room. " +
                    "The request has been cancelled."
        }

        val removed = removeOccupantFromRoom(
            rentalId = request.rentalId,
            roomId = request.roomId,
            username = request.tenantUsername
        )

        if (!removed) {
            return "Unable to remove tenant."
        }

        leaveRequests = leaveRequests.map {
            if (it.id == requestId) {
                it.copy(status = LeaveRequestStatus.APPROVED)
            } else {
                it
            }
        }

        return "Leave request approved. " +
                "${request.tenantUsername} has been removed from " +
                "${rental.name}."
    }

    // =====================================
    // CHAT HISTORY
    // =====================================

    private fun conversationKey(
        rentalId: Int
    ): Pair<String, Int> {

        return userName.lowercase() to rentalId
    }

    fun startConversation(rentalId: Int) {

        if (
            userName == "Guest" ||
            getRental(rentalId) == null
        ) {
            return
        }

        val key = conversationKey(rentalId)

        if (!chatHistory.containsKey(key)) {
            chatHistory = chatHistory + (key to emptyList())
        }
    }

    fun getMessages(
        rentalId: Int
    ): List<ChatMessage> {

        if (userName == "Guest") return emptyList()

        return chatHistory[conversationKey(rentalId)]
            ?: emptyList()
    }

    // =====================================
    // SEND AUTOMATED QUICK QUESTION
    // =====================================

    fun sendQuickQuestion(
        rentalId: Int,
        question: QuickQuestion
    ) {

        if (userName == "Guest") return

        val rental = getRental(rentalId)
            ?: return

        startConversation(rentalId)

        val answer = when (question) {

            QuickQuestion.AVAILABILITY -> {

                val availableRooms = rental.rooms.filter {
                    it.availableSpots > 0
                }

                when {
                    rental.rooms.isEmpty() ->
                        "Room availability information is not available."

                    availableRooms.isEmpty() ->
                        "Sorry, all rooms are currently full."

                    else -> {

                        val details = availableRooms.joinToString(", ") { room ->
                            val count = room.availableSpots

                            "${room.name}: $count available " +
                                    if (count == 1) "spot" else "spots"
                        }
                        "Available rooms: $details."
                    }
                }
            }

            QuickQuestion.RENT_PRICE ->
                "The rental price is ${rental.rentalPrice}."

            QuickQuestion.FACILITIES ->
                "Furnishing: ${rental.furnishing}. " +
                        "Wi-Fi: ${rental.wifi}."
        }

        val studentMessage = ChatMessage(
            rentalId = rentalId,
            sender = MessageSender.STUDENT,
            text = question.questionText
        )

        val automatedReply = ChatMessage(
            rentalId = rentalId,
            sender = MessageSender.AUTO_REPLY,
            text = answer
        )

        chatHistory = chatHistory + (
                conversationKey(rentalId) to (
                        getMessages(rentalId) +
                                studentMessage +
                                automatedReply
                        )
                )
    }

    // =====================================
    // OWNER RENTAL ENQUIRIES (NEW)
    // =====================================

    // The representative can view enquiries
    // ONLY for rentals they manage.
    //
    // Opening chat without asking a question
    // does not count as an enquiry.

    fun getOwnerEnquiries(): List<OwnerRentalEnquiry> {

        if (userName == "Guest") return emptyList()

        return chatHistory.mapNotNull { (key, messages) ->

            val studentUsername = key.first
            val rentalId = key.second

            val rental = getRental(rentalId)
                ?: return@mapNotNull null

            if (!canManage(rental)) {
                return@mapNotNull null
            }

            // Do not show the representative's own chat.
            if (studentUsername.equals(userName, true)) {
                return@mapNotNull null
            }

            // Only show actual questions, not empty chats.
            val hasStudentQuestion = messages.any {
                it.sender == MessageSender.STUDENT
            }

            if (!hasStudentQuestion) {
                return@mapNotNull null
            }

            val displayUsername = demoUsernames.firstOrNull {
                it.equals(
                    studentUsername,
                    ignoreCase = true
                )
            } ?: studentUsername

            OwnerRentalEnquiry(
                rentalId = rentalId,
                studentUsername = displayUsername,
                messages = messages
            )

        }.sortedWith(
            compareBy(
                { it.rentalId },
                { it.studentUsername.lowercase() }
            )
        )
    }

    // Owner can read an individual enquiry,
    // but cannot send a manual reply.
    fun getOwnerEnquiryMessages(
        rentalId: Int,
        studentUsername: String
    ): List<ChatMessage> {

        val rental = getRental(rentalId)
            ?: return emptyList()

        if (!canManage(rental)) {
            return emptyList()
        }

        return chatHistory[
            studentUsername.lowercase() to rentalId
        ] ?: emptyList()
    }
}
