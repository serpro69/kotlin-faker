package io.github.serpro69.kfaker

import java.time.OffsetDateTime
import kotlin.time.toJavaInstant
import kotlinx.datetime.toJavaZoneOffset

/**
 * Converts a shared timestamp to a JVM value with the same instant and fixed offset.
 *
 * @throws java.time.DateTimeException if the local date at that offset exceeds Java's date range.
 */
fun FakerTimestamp.toJavaOffsetDateTime(): OffsetDateTime =
    OffsetDateTime.ofInstant(instant.toJavaInstant(), offset.toJavaZoneOffset())
