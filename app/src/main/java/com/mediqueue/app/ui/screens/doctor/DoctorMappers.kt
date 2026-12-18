package com.mediqueue.app.ui.screens.doctor

import com.mediqueue.app.data.AppointmentDto
import com.mediqueue.app.data.QueueDto
import com.mediqueue.app.ui.screens.patient.formatTime
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale

/**
 * Backend e medicines ekta text. Protita medicine ek line:
 * "name | dosage | frequency | duration"
 * (porer step e patient er Prescriptions screen ei line gulo bhenge dekhabe)
 */
fun medicinesToText(list: List<MedicineEntry>): String =
    list.filter { it.name.isNotBlank() }.joinToString("\n") {
        listOf(it.name, it.dosage, it.frequency, it.duration).joinToString(" | ") { s -> s.trim() }
    }

fun List<AppointmentDto>.toDoctorAppointments(locale: Locale, noReason: String): List<DoctorAppointment> =
    sortedBy { it.startTime }.map {
        DoctorAppointment(
            id = it.id,
            time = formatTime(it.startTime, locale),
            patientName = it.patientName,
            reason = it.reason?.takeIf { r -> r.isNotBlank() } ?: noReason,
            department = it.departmentName,
            status = it.status,
            token = it.tokenNo,
            patientGender = it.patientGender,
            patientPhotoUrl = it.patientPhotoUrl
        )
    }

fun queueInfoOf(
    q: QueueDto,
    list: List<AppointmentDto>,
    department: String,
    locale: Locale,
    now: LocalTime = LocalTime.now()
): QueueControlInfo {
    val current = q.currentToken
    val numbered = list.filter {
        it.tokenNo != null && (it.status == "CONFIRMED" || it.status == "COMPLETED")
    }
    val servingRaw = if (current > 0) numbered.firstOrNull { it.tokenNo == current } else null
    // Slot time shesh hoye gele "Now serving" ar dekhabe na, prothom obosthay (—) fire jabe
    val slotOver = servingRaw?.let {
        runCatching { !LocalTime.parse(it.endTime).isAfter(now) }.getOrDefault(false)
    } ?: false
    val serving = if (slotOver) null else servingRaw
    val waiting = numbered
        .filter { it.status == "CONFIRMED" && (it.tokenNo ?: 0) > current }
        .sortedBy { it.tokenNo }
        .map { QueueEntry(it.tokenNo ?: 0, it.patientName, formatTime(it.startTime, locale)) }
    return QueueControlInfo(
        department = department,
        nowServingToken = if (current > 0 && !slotOver) current else null,
        nowServingName = serving?.patientName,
        nowServingTime = serving?.let { formatTime(it.startTime, locale) },
        waiting = waiting
    )
}

/** Requests inbox: one row per PENDING appointment. expired = slot already ended (can only be rejected) */
fun List<AppointmentDto>.toRequestItems(
    locale: Locale,
    noReason: String,
    now: LocalDateTime = LocalDateTime.now()
): List<RequestItem> = mapNotNull { a ->
    val date = runCatching { LocalDate.parse(a.slotDate) }.getOrNull() ?: return@mapNotNull null
    val end = runCatching { LocalTime.parse(a.endTime) }.getOrNull()
    RequestItem(
        id = a.id,
        patientName = a.patientName,
        patientGender = a.patientGender,
        patientPhotoUrl = a.patientPhotoUrl,
        date = date,
        timeRange = formatTime(a.startTime, locale) + " – " + formatTime(a.endTime, locale),
        reason = a.reason?.takeIf { it.isNotBlank() } ?: noReason,
        department = a.departmentName,
        expired = end != null && LocalDateTime.of(date, end).isBefore(now)
    )
}
