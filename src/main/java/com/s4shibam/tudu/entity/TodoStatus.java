package com.s4shibam.tudu.entity;

/**
 * Lifecycle states for a todo item. Stored as a string column
 * (EnumType.STRING) so DB values remain readable
 * and don't break if ordinal positions shift.
 */
public enum TodoStatus {
  PENDING,
  COMPLETED
}
