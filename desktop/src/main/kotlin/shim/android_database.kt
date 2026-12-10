@file:Suppress("unused")
package android.database

import java.io.Closeable

interface Cursor : Closeable {
    val count: Int
    val position: Int
    val columnCount: Int
    val columnNames: Array<String>
    val isClosed: Boolean
    fun moveToFirst(): Boolean
    fun moveToNext(): Boolean
    fun moveToPosition(position: Int): Boolean
    fun moveToLast(): Boolean
    fun getColumnIndex(columnName: String): Int
    fun getColumnIndexOrThrow(columnName: String): Int
    fun getColumnName(columnIndex: Int): String
    fun getString(columnIndex: Int): String?
    fun getInt(columnIndex: Int): Int
    fun getLong(columnIndex: Int): Long
    fun getDouble(columnIndex: Int): Double
    fun getFloat(columnIndex: Int): Float
    fun getBlob(columnIndex: Int): ByteArray?
    fun isNull(columnIndex: Int): Boolean
}

open class MatrixCursor(private val names: Array<String>) : Cursor {
    private val rows = ArrayList<Array<Any?>>()
    private var pos = -1
    private var closed = false
    fun addRow(values: Array<Any?>) { rows += values }
    fun addRow(values: Iterable<Any?>) { rows += values.toList().toTypedArray() }
    override val count get() = rows.size
    override val position get() = pos
    override val columnCount get() = names.size
    override val columnNames get() = names
    override val isClosed get() = closed
    override fun moveToFirst(): Boolean { pos = 0; return rows.isNotEmpty() }
    override fun moveToNext(): Boolean { pos++; return pos in rows.indices }
    override fun moveToPosition(position: Int): Boolean { pos = position; return pos in rows.indices }
    override fun moveToLast(): Boolean { pos = rows.size - 1; return rows.isNotEmpty() }
    override fun getColumnIndex(columnName: String): Int = names.indexOf(columnName)
    override fun getColumnIndexOrThrow(columnName: String): Int = names.indexOf(columnName).also { require(it >= 0) { "column '$columnName' does not exist" } }
    override fun getColumnName(columnIndex: Int): String = names[columnIndex]
    private fun cell(i: Int): Any? = rows.getOrNull(pos)?.getOrNull(i)
    override fun getString(columnIndex: Int): String? = cell(columnIndex)?.toString()
    override fun getInt(columnIndex: Int): Int = (cell(columnIndex) as? Number)?.toInt() ?: cell(columnIndex)?.toString()?.toIntOrNull() ?: 0
    override fun getLong(columnIndex: Int): Long = (cell(columnIndex) as? Number)?.toLong() ?: cell(columnIndex)?.toString()?.toLongOrNull() ?: 0L
    override fun getDouble(columnIndex: Int): Double = (cell(columnIndex) as? Number)?.toDouble() ?: 0.0
    override fun getFloat(columnIndex: Int): Float = (cell(columnIndex) as? Number)?.toFloat() ?: 0f
    override fun getBlob(columnIndex: Int): ByteArray? = cell(columnIndex) as? ByteArray
    override fun isNull(columnIndex: Int): Boolean = cell(columnIndex) == null
    override fun close() { closed = true }
}
