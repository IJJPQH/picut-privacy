package com.shineyie.android.base.util;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        test();
        assertEquals(4, 2 + 2);
    }

    private void test() {
        System.out.println("name = "+String.class.getName());
    }

}