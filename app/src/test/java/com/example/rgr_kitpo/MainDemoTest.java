package com.example.rgr_kitpo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.rgr_kitpo.list.SinglyLinkedList;
import com.example.rgr_kitpo.persist.Serializer;
import com.example.rgr_kitpo.persist.TextSerializer;
import com.example.rgr_kitpo.type.Comparator;
import com.example.rgr_kitpo.type.UserFactory;
import com.example.rgr_kitpo.type.UserType;
import com.example.rgr_kitpo.type.impl.IntegerBitSet;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Демонстрационный сценарий MainDemo из ЛР1: один и тот же набор операций
 * для каждого типа из фабрики плюс операции множества на клонах.
 */
public class MainDemoTest {

    private final UserFactory factory = new UserFactory();

    @Test
    public void scenarioRunsForEveryRegisteredType() throws Exception {
        List<String> types = factory.getTypeNameList();
        assertEquals(2, types.size());
        for (String typeName : types) {
            runScenario(factory.getBuilderByName(typeName));
        }
    }

    /** 10 шагов сценария ЛР1: addToEnd → insert → get → remove → forEach → sort → firstThat → save → load → toString. */
    private void runScenario(UserType proto) throws Exception {
        // [1] addToEnd x5
        SinglyLinkedList list = new SinglyLinkedList();
        for (String s : getInitial(proto)) {
            list.addToEnd(proto.parseValue(s));
        }
        assertEquals(5, list.size());

        // [2] insert(0, ...) и insert(2, ...)
        list.insert(0, proto.parseValue(getInsertHead(proto)));
        assertEquals(6, list.size());
        assertEquals(getInsertHead(proto), list.get(0).toString());

        list.insert(2, proto.parseValue(getInsertMid(proto)));
        assertEquals(7, list.size());
        assertEquals(getInsertMid(proto), list.get(2).toString());

        // [3] get(0), get(2), get(последний)
        assertNotNull(list.get(0));
        assertNotNull(list.get(2));
        assertNotNull(list.get(list.size() - 1));

        // [4] remove(0)
        Object removed = list.remove(0);
        assertEquals(getInsertHead(proto), removed.toString());
        assertEquals(6, list.size());

        // [5] forEach
        List<String> visited = new ArrayList<>();
        list.forEach(obj -> visited.add(obj.toString()));
        assertEquals(6, visited.size());
        assertEquals(list.toString(), "[" + String.join(", ", visited) + "]");

        // [6] sort по компаратору типа
        Comparator comp = proto.getTypeComparator();
        list.sort(comp);
        for (int i = 1; i < list.size(); i++) {
            assertTrue("порядок по компаратору типа", comp.compare(list.get(i - 1), list.get(i)) <= 0);
        }

        // [7] firstThat(toString().length() > 5)
        assertNotNull(list.firstThat(obj -> obj.toString().length() > 5));

        // [8] save (TextSerializer) в поток
        Serializer serializer = new TextSerializer();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        serializer.save(proto, list, out);
        assertTrue(out.toString("UTF-8").startsWith(proto.typeName() + "\n"));

        // [9] load из потока
        SinglyLinkedList loaded = serializer.load(factory, new ByteArrayInputStream(out.toByteArray()));
        assertEquals(list.size(), loaded.size());
        assertEquals(list.toString(), loaded.toString());

        // [10] итоговый toString
        assertTrue(list.toString().startsWith("[") && list.toString().endsWith("]"));
    }

    @Test
    public void setOperationsDemoUsesClonesAndKeepsOriginals() {
        IntegerBitSet a = (IntegerBitSet) new IntegerBitSet().parseValue("{1, 5, 10}");
        IntegerBitSet b = (IntegerBitSet) new IntegerBitSet().parseValue("{5, 10, 20}");

        IntegerBitSet union = (IntegerBitSet) a.clone();
        union.union(b);
        assertEquals("{1, 5, 10, 20}", union.toString());

        IntegerBitSet intersection = (IntegerBitSet) a.clone();
        intersection.intersection(b);
        assertEquals("{5, 10}", intersection.toString());

        IntegerBitSet difference = (IntegerBitSet) a.clone();
        difference.difference(b);
        assertEquals("{1}", difference.toString());

        assertEquals(3, a.cardinality());
        assertEquals(3, b.cardinality());
        assertTrue(a.contains(5));
        a.add(7);
        assertTrue(a.contains(7));
        assertEquals("{1, 5, 7, 10}", a.toString());
    }

    private static String[] getInitial(UserType proto) {
        return switch (proto.typeName()) {
            case "IntegerBitSet" -> new String[]{"{1, 5, 10}", "{3, 7}", "{2}", "{0, 4, 8, 12}", "{6}"};
            case "String" -> new String[]{"banana", "apple", "cherry", "date", "elderberry"};
            default -> new String[]{"a", "b", "c", "d", "e"};
        };
    }

    private static String getInsertHead(UserType proto) {
        return switch (proto.typeName()) {
            case "IntegerBitSet" -> "{99}";
            case "String" -> "zzz";
            default -> "x";
        };
    }

    private static String getInsertMid(UserType proto) {
        return switch (proto.typeName()) {
            case "IntegerBitSet" -> "{42}";
            case "String" -> "mmm";
            default -> "y";
        };
    }
}