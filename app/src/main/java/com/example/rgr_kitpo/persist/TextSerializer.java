package com.example.rgr_kitpo.persist;

import com.example.rgr_kitpo.list.SinglyLinkedList;
import com.example.rgr_kitpo.type.UserFactory;
import com.example.rgr_kitpo.type.UserType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Текстовая сериализация/десериализация структуры данных.
 * Формат файла:
 * <pre>
 * строка 1:  имя типа (например, "IntegerBitSet")
 * строка 2+: toString() каждого элемента списка
 * </pre>
 */
public class TextSerializer implements Serializer {

    /**
     * Сохраняет список в текстовый поток (UTF-8).
     *
     * @param typePrototype прототип типа — используется только для имени типа
     * @param list          сохраняемый список
     * @param out           поток для записи (закрывает вызывающая сторона)
     */
    @Override
    public void save(UserType typePrototype, SinglyLinkedList list, OutputStream out) throws IOException {
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        writer.print(typePrototype.typeName());
        writer.print('\n');
        list.forEach(obj -> {
            writer.print(obj.toString());
            writer.print('\n');
        });
        writer.flush();
    }


    @Override
    public String peekTypeName(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line = reader.readLine();
        return (line == null || line.trim().isEmpty()) ? null : line.trim();
    }

    /**
     * Загружает список из текстового потока.
     * Имя типа читается из первой строки, затем по нему
     * из фабрики берётся прототип для парсинга элементов.
     *
     * @param factory фабрика типов
     * @param in поток для чтения (закрывает вызывающая сторона)
     * @return новый список с загруженными элементами
     */
    @Override
    public SinglyLinkedList load(UserFactory factory, InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String typeName = reader.readLine();
        if (typeName == null || typeName.trim().isEmpty()) {
            throw new IOException("Файл пуст или не содержит имени типа");
        }
        UserType proto = factory.getBuilderByName(typeName.trim());
        if (proto == null) {
            throw new IOException("Неизвестный тип: \"" + typeName.trim() + "\"");
        }
        SinglyLinkedList list = new SinglyLinkedList();
        String line;
        while ((line = reader.readLine()) != null) {
            list.addToEnd(proto.parseValue(line));
        }
        return list;
    }
}