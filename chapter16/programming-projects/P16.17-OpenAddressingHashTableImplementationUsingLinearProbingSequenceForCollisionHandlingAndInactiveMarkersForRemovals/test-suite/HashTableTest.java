import org.junit.Assert;
import org.junit.Test;

import java.util.Iterator;
import java.util.Set; // todo why below import not used? static org.junit.Assert.*
import static org.junit.Assert.*;
// import static HashTableTestsUtilities.*; todo: figure out how to import these static methods

public class HashTableTest
{
    private HashTable hashTable;

    @org.junit.Before
    public void setUp()
    {
        hashTable = new HashTable(5);
    }

    @org.junit.Test
    public void add()
    {
        hashTable.add("Alfie");
        Assert.assertTrue("table doesn't contain added item", hashTable.contains("Alfie"));
        hashTable.add("Bob");
        Assert.assertTrue("table doesn't contain added item", hashTable.contains("Bob"));
    }

    @Test
    public void addToFullTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "Alfie", "Bob", "Carla", "David", "Ester", "Frank", "Greg");
        Assert.assertTrue("table doesn't contain added item", hashTable.containsAll(Set.of("Frank", "Greg")));

        Set set = HashTableTestsUtilities.createSet("Alfie", "Bob", "Carla", "David", "Ester", "Frank", "Greg");
        Assert.assertTrue("set doesn't contain all of hashTable items", set.containsAll(hashTable));
        Assert.assertTrue("hashTable doesn't contain all of set items", hashTable.containsAll(set));
        Assert.assertTrue("set and hashtable contain different number of items", hashTable.size() == set.size());
    }

    @org.junit.Test
    public void iteratorReturnsIterator()
    {
        HashTableTestsUtilities.assertExceptionIsNotThrown(() -> {
            Iterator iterator = hashTable.iterator();
        });
        Assert.assertNotNull("iterator is null", hashTable.iterator());
    }

    @org.junit.Test
    public void sizeWhenEmpty() {
        final int EXPECTED_EMPTY_SIZE = 0;
        Assert.assertEquals("expected zero", EXPECTED_EMPTY_SIZE, hashTable.size());
    }

    @Test
    public void sizeWhenNotEmpty() {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        Assert.assertEquals("expected size differs from actual", 3, hashTable.size());
    }

    @Test
    public void sizeAfterReachingInitialCapacity() {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three", "four", "five");
        Assert.assertEquals("expected size differs from actual", 5, hashTable.size());
    }

    @Test
    public void sizeAfterSurpassingInitialCapacity() {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three", "four", "five", "six", "seven");
        Assert.assertEquals("expected size differs from actual", 7, hashTable.size());
    }

    @Test
    public void sizeAfterAddingAndRemovingAllButOneItemPastInitialCapacity() {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three", "four", "five", "six", "seven");
        HashTableTestsUtilities.removeMany(hashTable, "seven", "one", "two", "three", "four", "five");
        Assert.assertEquals("expected size differs from actual", 1, hashTable.size());
    }
}