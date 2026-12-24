package com.example.rgr_kitpo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.rgr_kitpo.list.SinglyLinkedList;
import com.example.rgr_kitpo.persist.JsonSerializer;
import com.example.rgr_kitpo.type.UserFactory;
import com.example.rgr_kitpo.type.UserType;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Юнит-тесты JSON-сериализации (порт persist\JsonSerializer из ЛР1; в JVM-тестах org.json из Maven). */
public class JsonSerializerTest {

    /** Содержимое lab1\123.json — 12 элементов String, первый пустой. */
    private static final String SAMPLE_123_JSON = "{\n"
            + "  \"elements\": [\n"
            + "    \"\",\n"
            + "    \"djjj\",\n"
            + "    \"f\",\n"
            + "    \"fasdf\",\n"
            + "    \"i\",\n"
            + "    \"kqegoqeo\",\n"
            + "    \"qegoo\",\n"
            + "    \"qegq\",\n"
            + "    \"qerqrqw\",\n"
            + "    \"qge\",\n"
            + "    \"qw\",\n"
            + "    \"sddj\"\n"
            + "  ],\n"
            + "  \"typeName\": \"String\"\n"
            + "}\n";

    private final UserFactory factory = new UserFactory();
    private final JsonSerializer serializer = new JsonSerializer();

    private static InputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void saveProducesPrettyJsonWithTypeNameAndElements() throws Exception {
        UserType bits = factory.getBuilderByName("IntegerBitSet");
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(bits.parseValue("{1, 5, 10}"));
        list.addToEnd(bits.parseValue("{3, 7}"));
        list.addToEnd(bits.parseValue("{2}"));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        serializer.save(bits, list, out);
        String json = out.toString("UTF-8");

        assertTrue("pretty-print с отступом 2", json.contains("\n  \"typeName\": \"IntegerBitSet\""));
        assertTrue("pretty-print массива", json.contains("\n    \"{1, 5, 10}\""));

        JSONObject root = new JSONObject(json);
        assertEquals("IntegerBitSet", root.getString("typeName"));
        JSONArray elements = root.getJSONArray("elements");
        assertEquals(3, elements.length());
        assertEquals("{1, 5, 10}", elements.getString(0));
        assertEquals("{3, 7}", elements.getString(1));
        assertEquals("{2}", elements.getString(2));
    }

    @Test
    public void peekTypeNameReadsTypeNameField() throws Exception {
        assertEquals("String", serializer.peekTypeName(stream(SAMPLE_123_JSON)));

        UserType bits = factory.getBuilderByName("IntegerBitSet");
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(bits.parseValue("{1}"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        serializer.save(bits, list, out);
        assertEquals("IntegerBitSet", serializer.peekTypeName(new ByteArrayInputStream(out.toByteArray())));
    }

    @Test
    public void loadRoundTripForBothTypes() throws Exception {
        UserType bits = factory.getBuilderByName("IntegerBitSet");
        SinglyLinkedList sets = new SinglyLinkedList();
        sets.addToEnd(bits.parseValue("{1, 5, 10}"));
        sets.addToEnd(bits.parseValue("{3, 7}"));
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        serializer.save(bits, sets, out1);
        SinglyLinkedList loadedSets = serializer.load(factory, new ByteArrayInputStream(out1.toByteArray()));
        assertEquals(sets.toString(), loadedSets.toString());

        UserType string = factory.getBuilderByName("String");
        SinglyLinkedList strings = new SinglyLinkedList();
        strings.addToEnd(string.parseValue(""));
        strings.addToEnd(string.parseValue("banana"));
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        serializer.save(string, strings, out2);
        SinglyLinkedList loadedStrings = serializer.load(factory, new ByteArrayInputStream(out2.toByteArray()));
        assertEquals(2, loadedStrings.size());
        assertEquals("", loadedStrings.get(0).toString());
        assertEquals("banana", loadedStrings.get(1).toString());
    }

    @Test
    public void sample123JsonLoadsAsTwelveStrings() throws Exception {
        assertEquals("String", serializer.peekTypeName(stream(SAMPLE_123_JSON)));

        SinglyLinkedList loaded = serializer.load(factory, stream(SAMPLE_123_JSON));
        assertEquals(12, loaded.size());
        assertEquals("", loaded.get(0).toString());
        assertEquals("djjj", loaded.get(1).toString());
        assertEquals("sddj", loaded.get(11).toString());
    }

    @Test
    public void brokenAndUnknownJsonAreReportedAsIoException() {
        IOException brokenPeek = assertThrows(IOException.class, () -> serializer.peekTypeName(stream("{oops")));
        assertTrue(brokenPeek.getMessage().startsWith("Некорректный JSON: "));

        IOException brokenLoad = assertThrows(IOException.class, () -> serializer.load(factory, stream("{oops")));
        assertTrue(brokenLoad.getMessage().startsWith("Некорректный JSON: "));

        IOException unknown = assertThrows(IOException.class,
                () -> serializer.load(factory, stream("{\"typeName\":\"Nope\",\"elements\":[]}")));
        assertEquals("Неизвестный тип: \"Nope\"", unknown.getMessage());
    }
}