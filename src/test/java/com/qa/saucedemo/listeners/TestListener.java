package com.qa.saucedemo.listeners;

import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.testng.IConfigurationListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;

import com.qa.saucedemo.driver.DriverFactory;
import com.qa.saucedemo.reports.ExtentLogger;
import com.qa.saucedemo.reports.ExtentManager;
import com.qa.saucedemo.utils.ScreenshotUtil;

/** Extent report node per test + screenshot (file + embedded) on any failure, including setup failures. */
public class TestListener implements ITestListener, IConfigurationListener {

    private final ExtentReports extent = ExtentManager.get();

    @Override
    public void onTestStart(ITestResult r) {
        String name = r.getTestClass().getRealClass().getSimpleName() + " :: " + r.getMethod().getMethodName();
        if (r.getParameters().length > 0) {
            Object p = r.getParameters()[0];
            name += (p instanceof Map && ((Map<?, ?>) p).containsKey("TestCase"))
                    ? " [" + ((Map<?, ?>) p).get("TestCase") + "]" : " [" + p + "]";
        }
        ExtentTest t = extent.createTest(name, r.getMethod().getDescription());
        t.assignCategory(r.getMethod().getGroups());
        ExtentLogger.set(t);
    }

    @Override
    public void onTestSuccess(ITestResult r) {
        ExtentLogger.get().pass("PASSED");
    }

    @Override
    public void onTestFailure(ITestResult r) {
        ExtentLogger.get().fail(r.getThrowable());
        attachScreenshot(ExtentLogger.get(), r.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        ExtentTest t = ExtentLogger.get() != null ? ExtentLogger.get() : extent.createTest(r.getName());
        t.skip(r.getThrowable() == null ? "Skipped" : r.getThrowable().getMessage());
    }

    @Override
    public void onConfigurationFailure(ITestResult r) {
        ExtentTest t = extent.createTest("SETUP FAILED :: " + r.getMethod().getMethodName());
        t.fail(r.getThrowable());
        attachScreenshot(t, r.getMethod().getMethodName());
    }

    private void attachScreenshot(ExtentTest t, String name) {
        WebDriver d = DriverFactory.get();
        if (d == null) return;
        String file = ScreenshotUtil.toFile(d, name);
        String b64 = ScreenshotUtil.toBase64(d);
        if (b64 != null) t.fail("Screenshot", MediaEntityBuilder.createScreenCaptureFromBase64String(b64).build());
        if (file != null) t.info("Saved: " + file);
    }

    @Override
    public void onFinish(ITestContext c) {
        extent.flush();
    }
}
