package com.qa.saucedemo.reports;

import com.aventstack.extentreports.ExtentTest;

/** Thread-safe handle on the current test node, so pages and tests can log steps. */
public final class ExtentLogger {

    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private ExtentLogger() {}

    public static void set(ExtentTest t) { CURRENT.set(t); }

    public static ExtentTest get() { return CURRENT.get(); }

    public static void step(String msg) {
        if (CURRENT.get() != null) CURRENT.get().info(msg);
    }
}
