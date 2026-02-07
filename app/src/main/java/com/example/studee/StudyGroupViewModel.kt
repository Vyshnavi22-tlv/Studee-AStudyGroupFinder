package com.example.studee

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.util.UUID

class StudyGroupViewModel : ViewModel() {

    // Current user name (you can set this from login/userinfo screen)
    var currentUserName: String = "CurrentUser"

    // This list updates UI automatically
    private val _allGroups = mutableStateListOf<StudyGroup>()

    // User's joined groups
    private val _userGroupIds = mutableStateListOf<String>()

    // Chat messages - organized by group ID
    private val _allMessages = mutableMapOf<String, SnapshotStateList<ChatMessage>>()

    // Expose only the groups the user has joined
    val groups: List<StudyGroup>
        get() = _allGroups.filter { _userGroupIds.contains(it.id) }

    init {
        // Initialize with some sample groups
        addSampleGroups()
    }

    private fun addSampleGroups() {
        val sampleGroups = listOf(
            StudyGroup(
                id = UUID.randomUUID().toString(),
                name = "Math Warriors",
                domain = "Mathematics",
                description = "Advanced math problem solving",
                maxMembers = 10,
                creatorName = "John Doe",
                members = mutableListOf("John Doe")
            ),
            StudyGroup(
                id = UUID.randomUUID().toString(),
                name = "AI Researchers",
                domain = "Artificial Intelligence",
                description = "Deep learning and AI research",
                maxMembers = 8,
                creatorName = "Jane Smith",
                members = mutableListOf("Jane Smith")
            ),
            StudyGroup(
                id = UUID.randomUUID().toString(),
                name = "Physics Legends",
                domain = "Physics",
                description = "Quantum mechanics study group",
                maxMembers = 12,
                creatorName = "Bob Wilson",
                members = mutableListOf("Bob Wilson")
            ),
            StudyGroup(
                id = UUID.randomUUID().toString(),
                name = "Competitive Programming Squad",
                domain = "Computer Science",
                description = "Preparing for coding competitions",
                maxMembers = 15,
                creatorName = "Alice Brown",
                members = mutableListOf("Alice Brown")
            )
        )
        _allGroups.addAll(sampleGroups)
        // Auto-join first two groups for demo
        _userGroupIds.add(sampleGroups[0].id)
        _userGroupIds.add(sampleGroups[1].id)

        // Initialize message lists for all groups
        sampleGroups.forEach { group ->
            _allMessages[group.id] = mutableStateListOf()
        }

        // Add some sample messages
        addSampleMessages(sampleGroups[0].id)
    }

    private fun addSampleMessages(groupId: String) {
        _allMessages[groupId]?.addAll(
            listOf(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    groupId = groupId,
                    senderName = "John Doe",
                    message = "Welcome to the group! Let's collaborate and learn together.",
                    timestamp = System.currentTimeMillis() - 3600000 // 1 hour ago
                ),
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    groupId = groupId,
                    senderName = "Sarah Lee",
                    message = "Hi everyone! Excited to be here!",
                    timestamp = System.currentTimeMillis() - 1800000 // 30 min ago
                )
            )
        )
    }

    fun addGroup(name: String, domain: String = "", description: String = "", maxMembers: Int = 10) {
        val newGroup = StudyGroup(
            id = UUID.randomUUID().toString(),
            name = name,
            domain = domain,
            description = description,
            maxMembers = maxMembers,
            creatorName = currentUserName,
            members = mutableListOf(currentUserName)
        )
        _allGroups.add(newGroup)
        _userGroupIds.add(newGroup.id)
        _allMessages[newGroup.id] = mutableStateListOf()
    }

    fun getGroupById(groupId: String): StudyGroup? {
        return _allGroups.find { it.id == groupId }
    }

    fun getAvailableGroups(): List<StudyGroup> {
        // Return groups that user hasn't joined yet and aren't full
        return _allGroups.filter { group ->
            !_userGroupIds.contains(group.id) && group.members.size < group.maxMembers
        }
    }

    fun joinGroup(groupId: String): Boolean {
        val group = _allGroups.find { it.id == groupId } ?: return false

        if (group.members.size >= group.maxMembers) {
            return false
        }

        if (_userGroupIds.contains(groupId)) {
            return false
        }

        group.members.add(currentUserName)
        _userGroupIds.add(groupId)
        return true
    }

    fun leaveGroup(groupId: String) {
        val group = _allGroups.find { it.id == groupId } ?: return

        group.members.remove(currentUserName)
        _userGroupIds.remove(groupId)

        // If group becomes empty and user was creator, remove the group
        if (group.members.isEmpty()) {
            _allGroups.remove(group)
            _allMessages.remove(groupId)
        }
    }

    // Chat functionality
    fun getMessagesForGroup(groupId: String): List<ChatMessage> {
        return _allMessages[groupId] ?: emptyList()
    }

    fun sendMessage(groupId: String, messageText: String) {
        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            groupId = groupId,
            senderName = currentUserName,
            message = messageText,
            timestamp = System.currentTimeMillis()
        )

        _allMessages[groupId]?.add(message)
    }
}