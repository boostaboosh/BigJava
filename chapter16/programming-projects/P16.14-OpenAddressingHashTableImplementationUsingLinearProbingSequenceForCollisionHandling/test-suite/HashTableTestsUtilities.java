import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.fail;

public class HashTableTestsUtilities
{
    public static void addMany(HashTable hashTable, Object... objects)
    {
        hashTable.addAll(Arrays.asList(objects));
    }

    public static void removeMany(HashTable hashTable, Object... objects)
    {
        hashTable.removeAll(Arrays.asList(objects));
    }

    public static Set createSet(Object... objects)
    {
        Set set = new TreeSet();
        for (Object object : objects)
        {
            set.add(object);
        }
        return set;
    }

    public interface Executable
    {
        void execute();
    }

    public static void assertExceptionIsNotThrown(Executable executable)
    {
        try {
            executable.execute();
        } catch (Exception e)
        {
            fail(e.getClass().getName() + " was thrown");
        }
    }

    public static int countItems(Collection c)
    {
        int count = 0;
        for (Object item : c)
        {
            count++;
        }
        return count;
    }
}
