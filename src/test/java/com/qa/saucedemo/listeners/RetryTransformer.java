package com.qa.saucedemo.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IAnnotationTransformer;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

/** Retries a failed test once (configurable via retryCount) - absorbs flaky network on public demo sites. */
public class RetryTransformer implements IAnnotationTransformer {

    public static class Retry implements IRetryAnalyzer {
        private int attempts = 0;

        @Override
        public boolean retry(ITestResult result) {
            int max = com.qa.saucedemo.utils.ConfigReader.getInt("retryCount", 1);
            return attempts++ < max;
        }
    }

    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(Retry.class);
    }
}
