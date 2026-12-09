package com.example.contactmanagementsystem;

// Context naghatag og access sa app under test.
import android.content.Context;

// InstrumentationRegistry naghatag sa running instrumentation.
import androidx.test.platform.app.InstrumentationRegistry;
// AndroidJUnit4 nag-run sa test gamit ang Android test runner.
import androidx.test.ext.junit.runners.AndroidJUnit4;

// Test nag-mark sa method isip JUnit test case.
import org.junit.Test;
// RunWith nag-select sa runner para niini nga test class.
import org.junit.runner.RunWith;

// Static imports para magamit ang assertion methods.
import static org.junit.Assert.*;

/**
 * Instrumented test, nga mo-execute sa Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
// I-run kini nga class gamit ang AndroidJUnit4 runner.
@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {
    // Nag-mark niini nga method isip test.
    @Test
    public void useAppContext() {
        // Context sa app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        // Check kung sakto ang package nga naka-install ug nag-run.
        assertEquals("com.example.contactmanagementsystem", appContext.getPackageName());
    }
}