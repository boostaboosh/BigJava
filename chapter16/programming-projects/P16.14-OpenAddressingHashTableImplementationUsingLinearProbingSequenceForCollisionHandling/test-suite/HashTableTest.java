import org.junit.Assert;
import org.junit.Test;

import java.util.Iterator;
import java.util.Set;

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

    @Test
    public void addingSameItemsDoesNotCreateDuplicates()
    {
        HashTableTestsUtilities.addMany(hashTable, "Alfie", "Bob", "Bob", "Carla", "David", "Ester", "Frank", "Greg", "Greg", "Greg", "Alfie");
        Set set = HashTableTestsUtilities.createSet("Alfie", "Bob", "Carla", "David", "Ester", "Frank", "Greg");
        Assert.assertTrue("set doesn't contain all of hashTable items", set.containsAll(hashTable));
        Assert.assertTrue("hashTable doesn't contain all of set items", hashTable.containsAll(set));
        Assert.assertEquals("set and hashtable contain different number of items", set.size(), HashTableTestsUtilities.countItems(hashTable));
    }

    @Test
    public void gettingExistingItemAfterIncrementedTableSizeRetrievesItem()
    {
        HashTableTestsUtilities.addMany(hashTable, "Alfie", "Bob", "Carla", "David", "Ester", "Frank", "Greg");
        Assert.assertTrue("set ", hashTable.containsAll(HashTableTestsUtilities.createSet("Alfie", "Bob", "Carla", "David", "Ester", "Frank", "Greg")));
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

    @Test
    public void containsReturnsFalseWhenItemNotInSet()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        Assert.assertFalse("expected contains to return false for item not in set", hashTable.contains("five"));
    }

    @Test
    public void containsReturnsTrueWhenItemInSet()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        Assert.assertTrue("expected contains to return true for item in set", hashTable.contains("two"));
    }

    @Test
    public void containsReturnsTrueWhenFirstOfTwoItemsWithSameHashCodeIsRemoved()
    {
        HashTableTestsUtilities.addMany(hashTable, "Ugh", "VII");
        hashTable.remove("Ugh");
        Assert.assertTrue("expected table to still contain \"VII\" after \"Ugh\" was removed", hashTable.contains("VII"));
        int count = HashTableTestsUtilities.countItems(hashTable);
        int expectedCount = 1;
        Assert.assertEquals(String.format("expected item count of %d but actual count is %d", expectedCount, count), expectedCount, count);
    }

    @Test
    public void removeRemovesItemFromSet()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        Assert.assertTrue("expected remove() to return true for item in set", hashTable.remove("two"));
        Set expected = HashTableTestsUtilities.createSet("one", "three");
        Assert.assertTrue("set doesn't contain all of hashTable items", expected.containsAll(hashTable));
        Assert.assertTrue("hashTable doesn't contain all of set items", hashTable.containsAll(expected));
        Assert.assertTrue("set and hashtable contain different number of items", hashTable.size() == expected.size());
    }

    @Test
    public void removeKeepsAllOtherItemsWhenTableHasManyCollisions()
    {
        hashTable = new HashTable(12);
        HashTableTestsUtilities.addMany(hashTable, 0, 12, 3, 15, 6, 18, 9, 21, 8);
        hashTable.remove(8);
        Set otherItems = HashTableTestsUtilities.createSet(0, 12, 3, 15, 6, 18, 9, 21);
        Assert.assertTrue("hashtable doesn't contain all other items", hashTable.containsAll(otherItems));
        Assert.assertTrue("hash table contains extra items compared to expected", otherItems.containsAll(hashTable));
        int count = HashTableTestsUtilities.countItems(hashTable);
        int expectedCount = otherItems.size();
        Assert.assertEquals(String.format("expected item count of %d but actual count is %d", expectedCount, count), expectedCount, count);
    }

    @Test
    public void removeRemovesItemWhenItemInLastPositionOfTable()
    {
        hashTable = new HashTable(10);
        HashTableTestsUtilities.addMany(hashTable, 0, 8, 9);
        hashTable.remove(9);
        Set expected = HashTableTestsUtilities.createSet(0, 8);
        Assert.assertTrue(hashTable.containsAll(expected));
        Assert.assertTrue(expected.containsAll(hashTable));
        Assert.assertTrue(expected.size() == HashTableTestsUtilities.countItems(hashTable));
    }

    @Test
    public void removeRemovesItemWhenItemWrappedAroundToFirstPositionOfTable()
    {
        hashTable = new HashTable(4);
        HashTableTestsUtilities.addMany(hashTable, 0, 3, 7);
        hashTable.remove(7);
        Set expected = HashTableTestsUtilities.createSet(0, 3);
        Assert.assertTrue(hashTable.containsAll(expected));
        Assert.assertTrue(expected.containsAll(hashTable));
        Assert.assertTrue(expected.size() == HashTableTestsUtilities.countItems(hashTable));
    }

    @Test
    public void addAddsAnItemWithANegativeCompressedHashCode()
    {
        hashTable = new HashTable(12);
        HashTableTestsUtilities.addMany(hashTable, "textbook");
        Set expected = HashTableTestsUtilities.createSet("textbook");
        Assert.assertTrue(hashTable.containsAll(expected));
        Assert.assertTrue(expected.containsAll(hashTable));
        Assert.assertTrue(expected.size() == HashTableTestsUtilities.countItems(hashTable));
    }
}
