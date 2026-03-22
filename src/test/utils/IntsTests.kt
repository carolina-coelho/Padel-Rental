package pt.isel.ls.utils

import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

fun indexOfBinary(
    array: IntArray,
    value: Int,
    fromIndex: Int,
    toIndex: Int,
): Int {
    require(fromIndex <= toIndex) { "fromIndex must be <= toIndex" }
    require(fromIndex >= 0 && toIndex <= array.size) { "Indexes out of bounds" }

    var low = fromIndex
    var high = toIndex - 1

    while (low <= high) {
        val mid = (low + high).ushr(1) // avoids overflow
        val midVal = array[mid]

        when {
            midVal < value -> low = mid + 1
            midVal > value -> high = mid - 1
            else -> return mid // found
        }
    }
    return -(low + 1) // not found
}

class IntsTests {
    @Test
    fun max_returns_greatest() {
        assertEquals(1, max(1, -2))
        assertEquals(1, max(-2, 1))
        assertEquals(-1, max(-1, -2))
        assertEquals(-1, max(-2, -1))
    }

    @Test
    fun indexOfBinary_throws_IllegalArgumentException_if_indexes_are_not_valid() {
        assertFailsWith<IllegalArgumentException> {
            // Arrange
            val v = intArrayOf(1, 2, 3)

            // Act
            val ix: Int = indexOfBinary(v, 2, 1, 4)

            // Assert
            assertTrue(ix < 0)
        }
    }

    @Test
    fun indexOfBinary_right_bound_parameter_is_exclusive() {
        val v = intArrayOf(2, 2, 2)
        val ix: Int = indexOfBinary(v, 1, 1, 2)
        assertTrue(ix < 0)
    }
}
