package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.models.TaskPriority
import com.example.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read StudyMate app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("StudyMate", appName)
    }

    @Test
    fun `verify initial sample tasks statistics and priorities`() {
        val sampleTasks = DateUtils.getInitialSampleTasks()
        assertTrue(sampleTasks.isNotEmpty())
        val total = sampleTasks.size
        val pending = sampleTasks.count { !it.isCompleted }
        val completed = sampleTasks.count { it.isCompleted }
        assertEquals(total, pending + completed)
        assertTrue(sampleTasks.any { it.priority == TaskPriority.HIGH })
    }
}
