import org.junit.Assert;
import org.junit.Test;

import java.util.*;

public class HashTableIteratorTest
{
    private HashTable hashTable;
    private Iterator iterator;

    @org.junit.Before
    public void setUp()
    {
        hashTable = new HashTable(5);
    }

    @Test
    public void hasNextReturnsTrueWhenAtMiddleOfNonEmptyHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next(); // one | two three
        boolean hasNext = iterator.hasNext();
        Assert.assertTrue("has next at middle of on non empty hash table should return true", hasNext);
    }

    @Test
    public void hasNextReturnsFalseWhenAtStartOfEmptyHashTable()
    {
        iterator = hashTable.iterator();
        boolean hasNext = iterator.hasNext();
        Assert.assertFalse("hasNext on empty hash table should return false", hasNext);
    }

    @Test
    public void hasNextReturnsTrueWhenAtStartOfNonEmptyHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        boolean hasNext = iterator.hasNext();
        Assert.assertTrue("has next at start of non empty hash table should return true", hasNext);
    }

    @Test
    public void hasNextReturnsFalseWhenAtEndOfNonEmptyHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next(); // one | two three
        iterator.next(); // one two | three
        iterator.next(); // one two three |
        boolean hasNext = iterator.hasNext(); // expected false
        Assert.assertFalse("has next at end of non empty hash table should return false", hasNext);
    }

    @Test
    public void nextThrowsConcurrentModificationExceptionIfHashTableModifiedOutsideOfIterator()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next();
        hashTable.add("a fourth item");
        Assert.assertThrows(
                "Mutating the hash table outside of the iterator and then mutating the iterator with next() should have thrown a ConcurrentModificationException but didn't.",
                ConcurrentModificationException.class, () ->
                {
                    iterator.next();
                });
    }

    @Test
    public void removeThrowsConcurrentModificationExceptionIfHashTableModifiedOutsideOfIterator()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next(); // one | two three
        hashTable.add("a fourth item");
        Assert.assertThrows(
                "Mutating the hash table outside of the iterator and then mutating the iterator with remove() should have thrown a ConcurrentModificationException but didn't.",
                ConcurrentModificationException.class, () ->
                {
                    iterator.remove();
                });
    }

    @Test
    public void iteratingOverHashTableWithNextReturnsEachItemOnce()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        Set actualIteratedItems = HashTableTestsUtilities.createSet();
        iterator = hashTable.iterator();
        while(iterator.hasNext())
        {
            actualIteratedItems.add(iterator.next());
        }
        Set expectedIteratedItems = HashTableTestsUtilities.createSet("one", "two", "three");
        Assert.assertTrue("actual iterated items doesn't contain all expected iterated items", actualIteratedItems.containsAll(expectedIteratedItems));
        Assert.assertTrue("expected iterated items doesn't contain all actual iterated items", expectedIteratedItems.containsAll(actualIteratedItems));
        Assert.assertTrue("expected iterated items are different amount compared to actual iterated items", expectedIteratedItems.size() == actualIteratedItems.size());
    }

    @Test
    public void nextThrowsNoSuchElementExceptionInEmptyHashTable()
    {
        iterator = hashTable.iterator();
        Assert.assertThrows(
                "Calling next() should have thrown NoSuchElementException on an empty hash table.",
                NoSuchElementException.class, () ->
                {
                    iterator.next();
                });
    }

    @Test
    public void nextThrowsNoSuchElementExceptionWhenNoMoreItemsLeftInHashTable()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        for(int counter = 0; counter < 3; counter++) { iterator.next(); }
        Assert.assertThrows(
                "Calling next() should have thrown NoSuchElementException at the end of a non-empty hash table.",
                NoSuchElementException.class, () ->
                {
                    iterator.next();
                });
    }

    @Test
    public void removeRemovesLastItemReturnedByNextFromHashTable()
    {
        String item = "first";
        hashTable.add(item);
        iterator = hashTable.iterator();
        iterator.next();
        iterator.remove();
        Assert.assertFalse(String.format("Calling remove() should have removed the item %s form the hashtable", item), hashTable.contains(item));
    }

    @Test
    public void removeThrowsIllegalStateExceptionIfNextMethodHasNotYetBeenCalled()
    {
        String item = "first";
        hashTable.add(item);
        iterator = hashTable.iterator();
        Assert.assertThrows("Calling remove() should have thrown an IllegalStateException when the next method was not called beforehand.", IllegalStateException.class, () -> iterator.remove());
    }

    @Test
    public void removeThrowsIllegalStateExceptionIfCalledImmediatelyAfterCallingRemove()
    {
        HashTableTestsUtilities.addMany(hashTable, "one", "two", "three");
        iterator = hashTable.iterator();
        iterator.next();
        iterator.next();
        iterator.remove();
        Assert.assertThrows("Calling remove() immediately after calling remove() should throw an IllegalStateException.", IllegalStateException.class, () -> iterator.remove());
    }

    @Test
    public void removingEveryItemWhileIteratingEmptiesTable()
    {
        hashTable = new HashTable(4);
        HashTableTestsUtilities.addMany(hashTable, 1, 5);
        hashTable.clear();
        Assert.assertEquals("should be empty", 0, HashTableTestsUtilities.countItems(hashTable));
    }

    @Test
    public void removeDoesNotIterateCollidingHashCodeItemsPlacedInPositionWrappedToStartTwiceWhenCollidingHashItemIsRemoved()
    {
        hashTable = new HashTable(4);
        HashTableTestsUtilities.addMany(hashTable, 3, 7);
        iterator = hashTable.iterator();
        iterator.next();
        iterator.next();
        iterator.remove();
        Assert.assertFalse("hash table has more items when it shouldn't", iterator.hasNext());

        hashTable = new HashTable(4);
        HashTableTestsUtilities.addMany(hashTable, 2, 3, 6); // [6, N, 2, 3]
        iterator = hashTable.iterator(); // |6 N 2 3
        iterator.next(); // 6 | 2 3
        iterator.next(); // 6 2 | 3
        iterator.remove(); // 6 | 3  [N, N, 6, 3]
        int actualNextItem = (int) iterator.next(); // 6 3 |
        int expectedNextItem = 3;
        Assert.assertEquals("expected item does not match", expectedNextItem, actualNextItem);
        Assert.assertFalse("hash table has more items when it shouldn't", iterator.hasNext());

        hashTable = new HashTable(5);
        HashTableTestsUtilities.addMany(hashTable, 3, 8, 13); // [13, N, N, 3 , 8]
        iterator = hashTable.iterator(); // | 13 3 8
        iterator.next(); // 13 | 3 8
        iterator.next(); // 13 3 | 8 [13, N, N, 3, 8]
        iterator.remove(); // 13 | 8 [N, N, N, 8, 13]
        actualNextItem = (int) iterator.next(); // 13 8 |
        expectedNextItem = 8;
        Assert.assertEquals("expected item does not match", expectedNextItem, actualNextItem);
        Assert.assertFalse("hash table has more items when it shouldn't", iterator.hasNext());
    }
}
