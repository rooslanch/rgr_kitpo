package com.example.rgr_kitpo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.rgr_kitpo.list.SinglyLinkedList;
import com.example.rgr_kitpo.persist.TextSerializer;
import com.example.rgr_kitpo.type.UserFactory;
import com.example.rgr_kitpo.type.UserType;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Юнит-тесты текстовой сериализации (порт persist\TextSerializer из ЛР1 на потоки). */
public class TextSerializerTest {

    private final UserFactory factory = new UserFactory();
    private final TextSerializer serializer = new TextSerializer();

    private static InputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    private SinglyLinkedList bitSets() {
        UserType bits = factory.getBuilderByName("IntegerBitSet");
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(bits.parseValue("{1, 5, 10}"));
        list.addToEnd(bits.parseValue("{3, 7}"));
        list.addToEnd(bits.parseValue("{2}"));
        return list;
    }

    @Test
    public void saveWritesTypeNameThenElementsWithLf() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        serializer.save(factory.getBuilderByName("IntegerBitSet"), bitSets(), out);
        String text = out.toString("UTF-8");
        assertEquals("IntegerBitSet\n{1, 5, 10}\n{3, 7}\n{2}\n", text);
        assertFalse("переводы строк не должны зависеть от ОС (CRLF)", text.contains("\r"));
    }

    @Test
    public void peekTypeNameReturnsFirstLine() throws Exception {
        assertEquals("IntegerBitSet", serializer.peekTypeName(stream("IntegerBitSet\n{1}\n")));
        assertEquals("String", serializer.peekTypeName(stream("  String  \nx\n")));
        assertNull(serializer.peekTypeName(stream("   \nx\n")));
        assertNull(serializer.peekTypeName(stream("")));
    }

    @Test
    public void loadRestoresSavedList() throws Exception {
        UserType bits = factory.getBuilderByName("IntegerBitSet");
        SinglyLinkedList source = bitSets();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        serializer.save(bits, source, out);

        SinglyLinkedList loaded = serializer.load(factory, new ByteArrayInputStream(out.toByteArray()));
        assertEquals(source.size(), loaded.size());
        assertEquals(source.toString(), loaded.toString());
        assertEquals("[{1, 5, 10}, {3, 7}, {2}]", loaded.toString());
    }

    @Test
    public void emptyStringElementIsNotSkipped() throws Exception {
        UserType string = factory.getBuilderByName("String");
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(string.parseValue(""));
        list.addToEnd(string.parseValue("banana"));
        list.addToEnd(string.parseValue("x"));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        serializer.save(string, list, out);
        assertEquals("String\n\nbanana\nx\n", out.toString("UTF-8"));

        SinglyLinkedList loaded = serializer.load(factory, new ByteArrayInputStream(out.toByteArray()));
        assertEquals(3, loaded.size());
        assertEquals("", loaded.get(0).toString());
        assertEquals("banana", loaded.get(1).toString());
        assertEquals("x", loaded.get(2).toString());
    }

    @Test
    public void loadRejectsEmptyStreamAndUnknownType() {
        IOException empty = assertThrows(IOException.class, () -> serializer.load(factory, stream("")));
        assertEquals("Файл пуст или не содержит имени типа", empty.getMessage());

        IOException blank = assertThrows(IOException.class, () -> serializer.load(factory, stream("   \nx\n")));
        assertEquals("Файл пуст или не содержит имени типа", blank.getMessage());

        IOException unknown = assertThrows(IOException.class, () -> serializer.load(factory, stream("Nope\nx\n")));
        assertEquals("Неизвестный тип: \"Nope\"", unknown.getMessage());
    }

    @Test
    public void serializerDoesNotCloseCallerStreams() throws Exception {
        UserType bits = factory.getBuilderByName("IntegerBitSet");
        SinglyLinkedList list = bitSets();

        final boolean[] outClosed = {false};
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        FilterOutputStream guardedOut = new FilterOutputStream(raw) {
            @Override
            public void close() throws IOException {
                outClosed[0] = true;
                super.close();
            }
        };
        serializer.save(bits, list, guardedOut);
        assertFalse("save() не должен закрывать поток", outClosed[0]);
        assertTrue("данные должны быть сброшены (flush)", raw.size() > 0);

        byte[] data = raw.toByteArray();
        final boolean[] peekClosed = {false};
        FilterInputStream peekIn = new FilterInputStream(new ByteArrayInputStream(data)) {
            @Override
            public void close() throws IOException {
                peekClosed[0] = true;
                super.close();
            }
        };
        assertEquals("IntegerBitSet", serializer.peekTypeName(peekIn));
        assertFalse("peekTypeName() не должен закрывать поток", peekClosed[0]);

        final boolean[] loadClosed = {false};
        FilterInputStream loadIn = new FilterInputStream(new ByteArrayInputStream(data)) {
            @Override
            public void close() throws IOException {
                loadClosed[0] = true;
                super.close();
            }
        };
        assertEquals(list.size(), serializer.load(factory, loadIn).size());
        assertFalse("load() не должен закрывать поток", loadClosed[0]);
    }
}