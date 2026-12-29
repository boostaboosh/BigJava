import java.util.*;

/**
 * A class for experimenting with methods I learn about so that I can learn about it.
 * Then I can see with my own eyes what a method does and run experiments with it.
 * I will keep this program open in the background as I learn so that I can make this kind of
 * experimentation easy and natural.
 */
public class MethodDemonstration
{
   /**
    * The main method where the Java program begins execution.
    * @param args the arguments passed to the program
    */
   public static void main(String[] args)
   {
      ArrayList al = new ArrayList();
      System.out.println("textbook".hashCode());
      int floordiv = Math.floorDiv(-10, 3);
      int neg = -10 % 3;
      int pos = Math.floorMod(-10, 3);
      System.out.println("neg" + neg + ", pos: " + pos + " floordiv: " + floordiv);
   }

   private static boolean test(Object one, Object two)
   {
      return one != null && two != null;
   }

   public static void doThing(String part)
   {
      String regex = "\\d";
   }

}
