package com.example.spenddo.data.mapper

import com.example.spenddo.data.local.entity.TodoEntity
import com.example.spenddo.domain.model.Todo
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

fun TodoEntity.toDomain() = Todo(
    id = id,
    date = LocalDate.ofEpochDay(epochDay),
    title = title,
    isCompleted = isCompleted,
    createdAt = createdAt,
    time = timeMinutes?.let { LocalTime.ofSecondOfDay(TimeUnit.MINUTES.toSeconds(it.toLong())) }
)

fun Todo.toEntity() = TodoEntity(
    id = id,
    epochDay = date.toEpochDay(),
    title = title,
    isCompleted = isCompleted,
    createdAt = createdAt,
    timeMinutes = time?.let { TimeUnit.SECONDS.toMinutes(it.toSecondOfDay().toLong()).toInt() }
)
