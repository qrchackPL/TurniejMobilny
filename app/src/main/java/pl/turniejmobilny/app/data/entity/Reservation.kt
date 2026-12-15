package pl.turniejmobilny.app.data.entity

import androidx.room.PrimaryKey
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "reservations",
    indices = [
        Index(value = ["fieldId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Match::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Field::class,
            parentColumns = ["id"],
            childColumns = ["fieldId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class Reservation(
    @PrimaryKey
    val matchId: Long,

    val fieldId: Long,
    val startTime: String
)