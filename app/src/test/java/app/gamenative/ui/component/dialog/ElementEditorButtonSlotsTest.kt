package app.gamenative.ui.component.dialog

import com.winlator.inputcontrols.Binding
import com.winlator.inputcontrols.ControlElement
import com.winlator.widget.InputControlsView
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ElementEditorButtonSlotsTest {
    private val button = ControlElement(mockk<InputControlsView>(relaxed = true))
    private val standardSlots = listOf(0, 4, 5, 6, 7, 8)

    @Test
    fun secondaryActionIsVisibleOnlyWhileAssigned() {
        assertEquals(standardSlots, editableButtonSlots(button))
        button.setBindingAt(1, Binding.KEY_B)
        assertEquals(listOf(0, 1, 4, 5, 6, 7, 8), editableButtonSlots(button))
        button.setBindingAt(1, Binding.NONE)
        assertEquals(standardSlots, editableButtonSlots(button))
    }

    @Test
    fun clearingSecondaryRadialMenuRestoresGestureEditors() {
        button.setBindingAt(1, Binding.OPEN_RADIAL_MENU)
        assertEquals(listOf(0, 1), editableButtonSlots(button))
        button.setBindingAt(1, Binding.NONE)
        assertEquals(standardSlots, editableButtonSlots(button))
    }

    @Test
    fun primaryRadialMenuKeepsExistingSecondaryActionEditable() {
        button.setBindingAt(0, Binding.OPEN_RADIAL_MENU)
        button.setBindingAt(1, Binding.KEY_B)
        assertEquals(listOf(0, 1), editableButtonSlots(button))
        button.setBindingAt(1, Binding.NONE)
        assertEquals(listOf(0), editableButtonSlots(button))
    }
}
