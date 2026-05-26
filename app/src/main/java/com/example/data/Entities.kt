package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val encryptedCommand: String,
    val encryptedResponse: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String, // VOICE, ROUTINE, DEVICE_CONTROL
    val status: String // SUCCESS, FAILED
) {
    val decryptedCommand: String
        get() = EncryptionUtils.decrypt(encryptedCommand)

    val decryptedResponse: String
        get() = EncryptionUtils.decrypt(encryptedResponse)

    companion object {
        fun create(command: String, response: String, type: String, status: String): ActivityLog {
            return ActivityLog(
                encryptedCommand = EncryptionUtils.encrypt(command),
                encryptedResponse = EncryptionUtils.encrypt(response),
                type = type,
                status = status
            )
        }
    }
}

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val encryptedName: String,
    val encryptedActionsJson: String, // Action steps, e.g. ["torch_on", "volume_80", "brawl_stars"]
    val isActive: Boolean = true,
    val category: String = "GENEL",
    val timeText: String = "08:00"
) {
    val decryptedName: String
        get() = EncryptionUtils.decrypt(encryptedName)

    val decryptedActionsJson: String
        get() = EncryptionUtils.decrypt(encryptedActionsJson)

    companion object {
        fun create(name: String, actionsJson: String, isActive: Boolean = true, category: String = "GENEL", timeText: String = "08:00"): Routine {
            return Routine(
                encryptedName = EncryptionUtils.encrypt(name),
                encryptedActionsJson = EncryptionUtils.encrypt(actionsJson),
                isActive = isActive,
                category = category,
                timeText = timeText
            )
        }
    }
}
