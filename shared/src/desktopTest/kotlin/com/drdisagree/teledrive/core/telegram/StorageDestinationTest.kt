package com.drdisagree.teledrive.core.telegram

import org.junit.Assert.assertThrows
import org.junit.Test

class StorageDestinationTest {
    @Test fun onlyPrivateOwnerAloneMayReceiveData() {
        StorageDestination.requireSafe(true, true, true, 1, false)
        for (count in listOf(0, 2, 100)) {
            assertThrows(TelegramException::class.java) {
                StorageDestination.requireSafe(true, true, true, count, false)
            }
        }
        assertThrows(TelegramException::class.java) { StorageDestination.requireSafe(false, true, true, 1, false) }
        assertThrows(TelegramException::class.java) { StorageDestination.requireSafe(true, false, true, 1, false) }
        assertThrows(TelegramException::class.java) { StorageDestination.requireSafe(true, true, false, 1, false) }
        assertThrows(TelegramException::class.java) { StorageDestination.requireSafe(true, true, true, 1, true) }
    }
}
