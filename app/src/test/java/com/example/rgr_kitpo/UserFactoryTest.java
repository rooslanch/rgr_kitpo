package com.example.rgr_kitpo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.rgr_kitpo.type.Comparator;
import com.example.rgr_kitpo.type.UserFactory;
import com.example.rgr_kitpo.type.UserType;
import com.example.rgr_kitpo.type.impl.IntegerBitSet;
import com.example.rgr_kitpo.type.impl.StringType;

import org.junit.Test;

import java.io.InputStreamReader;
import java.util.Arrays;

/** Юнит-тесты фабрики типов (паттерн Прототип, принцип открытости-закрытости из ЛР1). */
public class UserFactoryTest {

    @Test
    public void factoryKnowsTwoTypesInRegistrationOrder() {
        UserFactory factory = new UserFactory();
        assertEquals(Arrays.asList("IntegerBitSet", "String"), factory.getTypeNameList());
        assertTrue(factory.getBuilderByName("IntegerBitSet") instanceof IntegerBitSet);
        assertTrue(factory.getBuilderByName("String") instanceof StringType);
        assertNull(factory.getBuilderByName("Unknown"));
    }

    @Test
    public void newTypeCanBeRegisteredWithoutChangingOtherCode() {
        UserFactory factory = new UserFactory();

        // «добавление нового ТД = класс + строка регистрации» (требование ЛР1)
        factory.register(new UserType() {
            @Override
            public String typeName() {
                return "Custom";
            }

            @Override
            public Object create() {
                return "custom";
            }

            @Override
            public Object clone() {
                return "custom";
            }

            @Override
            public Object readValue(InputStreamReader in) {
                return "custom";
            }

            @Override
            public Object parseValue(String ss) {
                return ss;
            }

            @Override
            public Comparator getTypeComparator() {
                return (o1, o2) -> 0;
            }
        });

        assertEquals(Arrays.asList("IntegerBitSet", "String", "Custom"), factory.getTypeNameList());
        assertEquals("Custom", factory.getBuilderByName("Custom").typeName());
        assertEquals("value", factory.getBuilderByName("Custom").parseValue("value"));
    }
}