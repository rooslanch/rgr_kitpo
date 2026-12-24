package com.example.rgr_kitpo;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;

import android.widget.ListAdapter;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Инструментальный smoke-тест (Батч 7, Q10 = a): экран стартует,
 * список типов приходит из фабрики, статус — стартовый, без выбранного типа
 * операция отвечает подсказкой (поведение ЛР1).
 */
@RunWith(AndroidJUnit4.class)
public class MainActivitySmokeTest {

    @Test
    public void activityStartsWithFactoryTypesAndInitialStatus() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.tvStatus)).check(matches(withText(R.string.status_initial)));
            onView(withId(R.id.ddType)).check(matches(withText("IntegerBitSet")));

            scenario.onActivity(activity -> {
                MaterialAutoCompleteTextView ddType = activity.findViewById(R.id.ddType);
                ListAdapter adapter = ddType.getAdapter();
                assertEquals(2, adapter.getCount());
                assertEquals("IntegerBitSet", adapter.getItem(0));
                assertEquals("String", adapter.getItem(1));
            });

            onView(withId(R.id.btnFind)).perform(click());
            onView(withId(R.id.tvStatus)).check(matches(withText(R.string.err_first_type)));
        }
    }
}