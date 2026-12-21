package com.sohail.api.core;

import java.util.Objects;

import org.openqa.selenium.WebDriver;

/**
 * Thread-safe manager for Selenium {@link WebDriver} instances.
 *
 * <p>Stores one driver per execution thread via {@link ThreadLocal} so parallel
 * TestNG runs and listeners (such as failure screenshot capture) can safely
 * access the active browser session when UI or hybrid tests are executed.
 * Pure API tests leave the thread-local unset.</p>
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> WEB_DRIVER = new ThreadLocal<>();

    private DriverManager() {
        throw new UnsupportedOperationException("DriverManager is a utility class and cannot be instantiated.");
    }

    /**
     * Returns the {@link WebDriver} bound to the current thread, or {@code null}
     * if no browser session is active.
     */
    public static WebDriver getDriver() {
        return WEB_DRIVER.get();
    }

    /**
     * Returns {@code true} if a {@link WebDriver} is bound to the current thread.
     */
    public static boolean hasDriver() {
        return WEB_DRIVER.get() != null;
    }

    /**
     * Binds a non-null {@link WebDriver} instance to the current thread.
     *
     * @param driver active WebDriver instance
     */
    public static void setDriver(WebDriver driver) {
        WEB_DRIVER.set(Objects.requireNonNull(driver, "WebDriver must not be null."));
    }

    /**
     * Removes the {@link WebDriver} reference from the current thread to avoid memory leaks.
     */
    public static void unload() {
        WEB_DRIVER.remove();
    }
}
