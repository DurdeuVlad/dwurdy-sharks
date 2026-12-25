package net.mcreator.sharks.gametest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marks a public static method that takes a GameTestHelper as a game test; see {@link SharkTestRegistration}. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SharkTest {
   /** Tests that share a batch run side by side, batches run one after another. */
   String batch();

   int timeoutTicks();

   boolean required() default true;
}
