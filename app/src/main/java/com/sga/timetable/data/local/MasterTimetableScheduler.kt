package com.sga.timetable.data.local

import com.sga.timetable.data.local.entity.TimetableEntryEntity
import com.sga.timetable.domain.model.WeekDays

/**
 * Builds a conflict-free master timetable for all four PU sections.
 * English and Kannada: exactly 3 periods per section per week (Mon–Sat regular slots).
 */
object MasterTimetableScheduler {

    private val sectionCodes = listOf("PU1G1", "PU1G2", "PU2G1", "PU2G2")

    private val subjectTeacherCode = mapOf(
        "PHY" to "SSR",
        "CHE" to "VR",
        "BIO" to "VB",
        "MAT" to "TIP",
        "ENG" to "Ravi",
        "KAN" to "DEV",
        "HIN" to "SL",
        "CS" to "CS"
    )

    private val sectionHomeRoom = mapOf(
        "PU1G1" to "Room 1",
        "PU1G2" to "Room 2",
        "PU2G1" to "Room 3",
        "PU2G2" to "Room 4"
    )

    private val subjectLabRoom = mapOf(
        "PHY" to "Physics Lab",
        "CHE" to "Chemistry Lab",
        "BIO" to "Biology Lab",
        "CS" to "Computer Lab"
    )

    data class Context(
        val sectionsByCode: Map<String, Long>,
        val subjectsByCode: Map<String, Long>,
        val teachersByCode: Map<String, Long>,
        val roomsByName: Map<String, Long>,
        val regularSlotIds: List<Long>,
        val kcetSlotId: Long,
        val neetSlotId: Long
    )

    /** sectionIndex 0..3 = PU1G1, PU1G2, PU2G1, PU2G2; periodIndex 0..7 = P1–P8 */
    private data class Cell(val subject: String, val lab: Boolean = false)

    fun build(context: Context): List<TimetableEntryEntity> {
        val entries = mutableListOf<TimetableEntryEntity>()
        val sectionBusy = mutableSetOf<Triple<Long, Int, Long>>()
        val teacherBusy = mutableSetOf<Triple<Long, Int, Long>>()
        val roomBusy = mutableSetOf<Triple<Long, Int, Long>>()

        fun assign(
            sectionCode: String,
            subjectCode: String,
            day: Int,
            slotId: Long,
            blockType: String = "REGULAR",
            useLab: Boolean = false
        ): Boolean {
            val sectionId = context.sectionsByCode[sectionCode] ?: return false
            val subjectId = context.subjectsByCode[subjectCode] ?: return false
            val teacherCode = subjectTeacherCode[subjectCode] ?: return false
            val teacherId = context.teachersByCode[teacherCode] ?: return false

            val secKey = Triple(sectionId, day, slotId)
            val teaKey = Triple(teacherId, day, slotId)
            if (secKey in sectionBusy || teaKey in teacherBusy) return false

            val roomName = if (useLab) {
                subjectLabRoom[subjectCode] ?: sectionHomeRoom[sectionCode]
            } else {
                sectionHomeRoom[sectionCode]
            } ?: return false
            val roomId = context.roomsByName[roomName] ?: return false
            val roomKey = Triple(roomId, day, slotId)
            if (roomKey in roomBusy) return false

            sectionBusy += secKey
            teacherBusy += teaKey
            roomBusy += roomKey
            entries += TimetableEntryEntity(
                sectionId = sectionId,
                dayOfWeek = day,
                timeSlotId = slotId,
                subjectId = subjectId,
                teacherId = teacherId,
                roomId = roomId,
                blockType = if (useLab) "LAB" else blockType
            )
            return true
        }

        fun placeDay(day: Int, row: List<List<Cell>>) {
            row.forEachIndexed { periodIndex, sectionRow ->
                val slotId = context.regularSlotIds[periodIndex]
                sectionRow.forEachIndexed { sectionIndex, cell ->
                    assign(sectionCodes[sectionIndex], cell.subject, day, slotId, useLab = cell.lab)
                }
            }
        }

        // Weekly English (3 each): G1 Mon/Wed/Fri P5; G2 Tue/Thu/Wed P6; G2G1 Mon/Wed/Fri P6/7; G2G2 Tue/Thu/Mon P7
        // Weekly Kannada (3 each): G1 Mon/Thu P6 + Sat P2; G2 Tue/Fri P6/7; G2G1 Tue/Wed/Fri P5/6; G2G2 Mon/Wed/Fri P5/7 (HIN∥KAN)
        val weekdayPlans = listOf(
            // Monday
            listOf(
                listOf(Cell("PHY"), Cell("CHE"), Cell("MAT"), Cell("BIO")),
                listOf(Cell("CHE"), Cell("MAT"), Cell("BIO"), Cell("PHY")),
                listOf(Cell("MAT"), Cell("BIO"), Cell("PHY"), Cell("CHE")),
                listOf(Cell("BIO"), Cell("PHY"), Cell("CHE"), Cell("MAT")),
                listOf(Cell("ENG"), Cell("HIN"), Cell("CS"), Cell("KAN")),   // G2: Hindi ∥ Kannada
                listOf(Cell("KAN"), Cell("BIO"), Cell("ENG"), Cell("CS")),   // G2: Biology ∥ CS
                listOf(Cell("CS"), Cell("MAT"), Cell("CHE"), Cell("ENG")),
                listOf(Cell("PHY", lab = true), Cell("CHE", lab = true), Cell("MAT"), Cell("BIO", lab = true))
            ),
            // Tuesday
            listOf(
                listOf(Cell("PHY"), Cell("CHE"), Cell("MAT"), Cell("BIO")),
                listOf(Cell("MAT"), Cell("BIO"), Cell("PHY"), Cell("CHE")),
                listOf(Cell("CHE"), Cell("PHY"), Cell("BIO"), Cell("MAT")),
                listOf(Cell("BIO"), Cell("MAT"), Cell("CHE"), Cell("PHY")),
                listOf(Cell("CS"), Cell("ENG"), Cell("KAN"), Cell("BIO")),
                listOf(Cell("MAT"), Cell("HIN"), Cell("PHY"), Cell("ENG")),
                listOf(Cell("CHE"), Cell("KAN"), Cell("CS"), Cell("MAT")),
                listOf(Cell("MAT"), Cell("PHY", lab = true), Cell("CHE", lab = true), Cell("BIO"))
            ),
            // Wednesday
            listOf(
                listOf(Cell("CHE"), Cell("PHY"), Cell("BIO"), Cell("MAT")),
                listOf(Cell("PHY"), Cell("BIO"), Cell("MAT"), Cell("CHE")),
                listOf(Cell("BIO"), Cell("MAT"), Cell("CHE"), Cell("PHY")),
                listOf(Cell("MAT"), Cell("CHE"), Cell("PHY"), Cell("BIO")),
                listOf(Cell("ENG"), Cell("HIN"), Cell("CS"), Cell("KAN")),   // G2: Hindi ∥ Kannada
                listOf(Cell("CS"), Cell("BIO"), Cell("KAN"), Cell("CS")),   // G2: Biology ∥ CS
                listOf(Cell("CS"), Cell("MAT"), Cell("ENG"), Cell("CHE")),
                listOf(Cell("CHE"), Cell("BIO", lab = true), Cell("PHY"), Cell("CS", lab = true))
            ),
            // Thursday
            listOf(
                listOf(Cell("MAT"), Cell("BIO"), Cell("PHY"), Cell("CHE")),
                listOf(Cell("BIO"), Cell("CHE"), Cell("MAT"), Cell("PHY")),
                listOf(Cell("PHY"), Cell("MAT"), Cell("CHE"), Cell("BIO")),
                listOf(Cell("CHE"), Cell("PHY"), Cell("BIO"), Cell("MAT")),
                listOf(Cell("CS"), Cell("KAN"), Cell("HIN"), Cell("MAT")),
                listOf(Cell("KAN"), Cell("ENG"), Cell("CS"), Cell("BIO")),   // G2: Biology ∥ CS
                listOf(Cell("MAT"), Cell("HIN"), Cell("PHY"), Cell("ENG")),
                listOf(Cell("BIO"), Cell("MAT"), Cell("PHY", lab = true), Cell("CHE", lab = true))
            ),
            // Friday
            listOf(
                listOf(Cell("BIO"), Cell("MAT"), Cell("CHE"), Cell("PHY")),
                listOf(Cell("MAT"), Cell("CHE"), Cell("PHY"), Cell("BIO")),
                listOf(Cell("CHE"), Cell("PHY"), Cell("BIO"), Cell("MAT")),
                listOf(Cell("PHY"), Cell("BIO"), Cell("MAT"), Cell("CHE")),
                listOf(Cell("ENG"), Cell("CS"), Cell("KAN"), Cell("PHY")),
                listOf(Cell("HIN"), Cell("KAN"), Cell("ENG"), Cell("CS")),   // G2: Biology ∥ CS
                listOf(Cell("CS"), Cell("HIN"), Cell("MAT"), Cell("PHY")),   // G2 Hindi (Kannada on Mon/Wed/Sat)
                listOf(Cell("BIO", lab = true), Cell("PHY"), Cell("MAT"), Cell("CS", lab = true))
            )
        )

        WeekDays.workingDays.forEachIndexed { index, day ->
            placeDay(day, weekdayPlans[index])
        }

        val saturdayPlan = listOf(
            listOf(Cell("PHY"), Cell("CHE"), Cell("MAT"), Cell("BIO")),
            listOf(Cell("KAN"), Cell("CHE"), Cell("BIO"), Cell("PHY")),       // PU1G1 3rd Kannada
            listOf(Cell("MAT"), Cell("BIO"), Cell("PHY"), Cell("CS")),       // G2: Biology ∥ CS
            listOf(Cell("CS"), Cell("ENG"), Cell("CHE"), Cell("KAN"))        // G2: Hindi ∥ Kannada (PU2G2 3rd KAN)
        )
        placeDay(WeekDays.SATURDAY, saturdayPlan)

        // KCET coaching: Physics, Chemistry, Biology, Maths only (all 4 sections daily).
        val kcetWeekly = listOf(
            listOf("MAT", "PHY", "CHE", "BIO"), // Mon — G1, G2, G1, G2
            listOf("PHY", "CHE", "BIO", "MAT"), // Tue
            listOf("CHE", "BIO", "MAT", "PHY"), // Wed
            listOf("BIO", "MAT", "PHY", "CHE"), // Thu
            listOf("MAT", "PHY", "CHE", "BIO")  // Fri
        )
        WeekDays.workingDays.forEachIndexed { index, day ->
            kcetWeekly[index].forEachIndexed { sectionIndex, subject ->
                assign(sectionCodes[sectionIndex], subject, day, context.kcetSlotId, blockType = "KCET")
            }
        }

        // NEET coaching: Physics, Chemistry, Biology only (3 sections per day — rotate the 4th).
        val neetWeekly = listOf(
            listOf("PHY", "CHE", "BIO", null),  // Mon — PU2G2 off
            listOf("CHE", "BIO", null, "PHY"),  // Tue — PU2G1 off
            listOf("BIO", null, "PHY", "CHE"),  // Wed — PU1G2 off
            listOf(null, "PHY", "CHE", "BIO"),  // Thu — PU1G1 off
            listOf("PHY", null, "BIO", "CHE")   // Fri — PU1G2 off
        )
        WeekDays.workingDays.forEachIndexed { index, day ->
            neetWeekly[index].forEachIndexed { sectionIndex, subject ->
                if (subject != null) {
                    assign(sectionCodes[sectionIndex], subject, day, context.neetSlotId, blockType = "NEET")
                }
            }
        }

        return entries
    }
}
