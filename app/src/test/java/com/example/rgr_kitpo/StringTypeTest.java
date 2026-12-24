package com.example.rgr_kitpo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.example.rgr_kitpo.type.Comparator;
import com.example.rgr_kitpo.type.impl.StringType;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Юнит-тесты типа данных StringType (второй хранимый тип из ЛР1). */
public class StringTypeTest {

    private final StringType proto = new StringType();

    @Test
    public void typeNameIsString() {
        assertEquals("String", proto.typeName());
    }

    @Test
    public void constructorsTreatNullAsEmpty() {
        assertEquals("", new StringType().getValue());
        assertEquals("", new StringType(null).getValue());
        assertEquals("banana", new StringType("banana").getValue());
    }

    @Test
    public void parseValueAndToStringWorkAsIs() {
        assertEquals("hello world", proto.parseValue("hello world").toString());
        assertEquals("", proto.parseValue("").toString());
        assertEquals("", proto.parseValue(null).toString());
    }

    @Test
    public void setValueTreatsNullAsEmpty() {
        StringType value = new StringType("x");
        value.setValue(null);
        assertEquals("", value.getValue());
        value.setValue("y");
        assertEquals("y", value.getValue());
    }

    @Test
    public void cloneIsIndependentAndCreateIsEmpty() {
        StringType source = (StringType) proto.parseValue("text");
        StringType copy = (StringType) source.clone();
        copy.setValue("other");
        assertEquals("text", source.getValue());
        assertEquals("other", copy.getValue());

        assertEquals("", ((StringType) proto.create()).getValue());
    }

    @Test
    public void comparatorIsLexicographic() {
        Comparator comparator = proto.getTypeComparator();
        assertTrue(comparator.compare(proto.parseValue("apple"), proto.parseValue("banana")) < 0);
        assertTrue(comparator.compare(proto.parseValue("cherry"), proto.parseValue("banana")) > 0);
        assertEquals(0, comparator.compare(proto.parseValue("same"), proto.parseValue("same")));
    }

    @Test
    public void equalsAndHashCode() {
        StringType a = new StringType("x");
        StringType b = (StringType) proto.parseValue("x");
        StringType c = new StringType("y");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertFalse(a.equals(null));
    }

    @Test
    public void readValueReadsOneLinePerCall() throws Exception {
        String data = "first\nsecond\n";
        InputStreamReader in = new InputStreamReader(
                new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
        assertEquals("first", proto.readValue(in).toString());
        assertEquals("second", proto.readValue(in).toString());
    }
}