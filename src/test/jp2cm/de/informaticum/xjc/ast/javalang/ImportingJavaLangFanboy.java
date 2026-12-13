package de.informaticum.xjc.ast.javalang;

import java.lang.Character.Subset;
import java.lang.Character.UnicodeBlock;
import java.lang.Character.UnicodeScript;
import java.lang.ModuleLayer.Controller;
import java.lang.ProcessBuilder.Redirect;
import java.lang.ProcessBuilder.Redirect.Type;
import java.lang.ProcessHandle.Info;
import java.lang.Runtime.Version;
import java.lang.StackWalker.Option;
import java.lang.StackWalker.StackFrame;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.lang.System.LoggerFinder;
import java.lang.Thread.State;
import java.lang.Thread.UncaughtExceptionHandler;

public abstract class ImportingJavaLangFanboy {

    /* * * Interfaces * * */

    public abstract Appendable getInstanceOfJavaLangAppendable();

    public abstract AutoCloseable getInstanceOfJavaLangAutoCloseable();

    public abstract CharSequence getInstanceOfJavaLangCharSequence();

    public abstract Cloneable getInstanceOfJavaLangCloneable();

    public abstract Comparable<?> getInstanceOfJavaLangComparable();

    public abstract Iterable<?> getInstanceOfJavaLangIterable();

    public abstract ProcessHandle getInstanceOfJavaLangProcessHandle();

    public abstract Info getInstanceOfJavaLangProcessHandleInfo();

    public abstract Readable getInstanceOfJavaLangReadable();

    public abstract Runnable getInstanceOfJavaLangRunnable();

    public abstract StackFrame getInstanceOfJavaLangStackWalkerStackFrame();

    public abstract Logger getInstanceOfJavaLangSystemLogger();

    public abstract UncaughtExceptionHandler getInstanceOfJavaLangThreadUncaughtExceptionHandler();

    /* * * Classes * * */

    public abstract Boolean getInstanceOfJavaLangBoolean();

    public abstract Byte getInstanceOfJavaLangByte();

    public abstract Character getInstanceOfJavaLangCharacter();

    public abstract Subset getInstanceOfJavaLangCharacterSubset();

    public abstract UnicodeBlock getInstanceOfJavaLangCharacterUnicodeBlock();

    public abstract Class<?> getInstanceOfJavaLangClass();

    public abstract ClassLoader getInstanceOfJavaLangClassLoader();

    public abstract ClassValue<?> getInstanceOfJavaLangClassValue();

    // java.lang.Compiler is omitted: it was removed in Java 21, so it cannot be resolved as runtime class on newer JDKs (the tests must not depend on the JDK version).

    public abstract Double getInstanceOfJavaLangDouble();

    public abstract Enum<?> getInstanceOfJavaLangEnum();

    public abstract Float getInstanceOfJavaLangFloat();

    public abstract InheritableThreadLocal<?> getInstanceOfJavaLangInheritableThreadLocal();

    public abstract Integer getInstanceOfJavaLangInteger();

    public abstract Long getInstanceOfJavaLangLong();

    public abstract Math getInstanceOfJavaLangMath();

    public abstract Module getInstanceOfJavaLangModule();

    public abstract ModuleLayer getInstanceOfJavaLangModuleLayer();

    public abstract Controller getInstanceOfJavaLangModuleLayerController();

    public abstract Number getInstanceOfJavaLangNumber();

    public abstract Object getInstanceOfJavaLangObject();

    public abstract Package getInstanceOfJavaLangPackage();

    public abstract Process getInstanceOfJavaLangProcess();

    public abstract ProcessBuilder getInstanceOfJavaLangProcessBuilder();

    public abstract Redirect getInstanceOfJavaLangProcessBuilderRedirect();

    public abstract Runtime getInstanceOfJavaLangRuntime();

    public abstract Version getInstanceOfJavaLangRuntimeVersion();

    public abstract RuntimePermission getInstanceOfJavaLangRuntimePermission();

    public abstract SecurityManager getInstanceOfJavaLangSecurityManager();

    public abstract Short getInstanceOfJavaLangShort();

    public abstract StackTraceElement getInstanceOfJavaLangStackTraceElement();

    public abstract StackWalker getInstanceOfJavaLangStackWalker();

    public abstract StrictMath getInstanceOfJavaLangStrictMath();

    public abstract String getInstanceOfJavaLangString();

    public abstract StringBuffer getInstanceOfJavaLangStringBuffer();

    public abstract StringBuilder getInstanceOfJavaLangStringBuilder();

    public abstract System getInstanceOfJavaLangSystem();

    public abstract LoggerFinder getInstanceOfJavaLangSystemLoggerFinder();

    public abstract Thread getInstanceOfJavaLangThread();

    public abstract ThreadGroup getInstanceOfJavaLangThreadGroup();

    public abstract ThreadLocal<?> getInstanceOfJavaLangThreadLocal();

    public abstract Throwable getInstanceOfJavaLangThrowable();

    public abstract Void getInstanceOfJavaLangVoid();

    /* * * Enums * * */

    public abstract UnicodeScript getInstanceOfJavaLangCharacterUnicodeScript();

    public abstract Type getInstanceOfJavaLangProcessBuilderRedirectType();

    public abstract Option getInstanceOfJavaLangStackWalkerOption();

    public abstract Level getInstanceOfJavaLangSystemLoggerLevel();

    public abstract State getInstanceOfJavaLangThreadState();

    /* * * Exceptions * * */

    public abstract ArithmeticException getInstanceOfJavaLangArithmeticException();

    public abstract ArrayIndexOutOfBoundsException getInstanceOfJavaLangArrayIndexOutOfBoundsException();

    public abstract ArrayStoreException getInstanceOfJavaLangArrayStoreException();

    public abstract ClassCastException getInstanceOfJavaLangClassCastException();

    public abstract ClassNotFoundException getInstanceOfJavaLangClassNotFoundException();

    public abstract CloneNotSupportedException getInstanceOfJavaLangCloneNotSupportedException();

    public abstract EnumConstantNotPresentException getInstanceOfJavaLangEnumConstantNotPresentException();

    public abstract Exception getInstanceOfJavaLangException();

    public abstract IllegalAccessException getInstanceOfJavaLangIllegalAccessException();

    public abstract IllegalArgumentException getInstanceOfJavaLangIllegalArgumentException();

    public abstract IllegalCallerException getInstanceOfJavaLangIllegalCallerException();

    public abstract IllegalMonitorStateException getInstanceOfJavaLangIllegalMonitorStateException();

    public abstract IllegalStateException getInstanceOfJavaLangIllegalStateException();

    public abstract IllegalThreadStateException getInstanceOfJavaLangIllegalThreadStateException();

    public abstract IndexOutOfBoundsException getInstanceOfJavaLangIndexOutOfBoundsException();

    public abstract InstantiationException getInstanceOfJavaLangInstantiationException();

    public abstract InterruptedException getInstanceOfJavaLangInterruptedException();

    public abstract LayerInstantiationException getInstanceOfJavaLangLayerInstantiationException();

    public abstract NegativeArraySizeException getInstanceOfJavaLangNegativeArraySizeException();

    public abstract NoSuchFieldException getInstanceOfJavaLangNoSuchFieldException();

    public abstract NoSuchMethodException getInstanceOfJavaLangNoSuchMethodException();

    public abstract NullPointerException getInstanceOfJavaLangNullPointerException();

    public abstract NumberFormatException getInstanceOfJavaLangNumberFormatException();

    public abstract ReflectiveOperationException getInstanceOfJavaLangReflectiveOperationException();

    public abstract RuntimeException getInstanceOfJavaLangRuntimeException();

    public abstract SecurityException getInstanceOfJavaLangSecurityException();

    public abstract StringIndexOutOfBoundsException getInstanceOfJavaLangStringIndexOutOfBoundsException();

    public abstract TypeNotPresentException getInstanceOfJavaLangTypeNotPresentException();

    public abstract UnsupportedOperationException getInstanceOfJavaLangUnsupportedOperationException();

    /* * * Errors * * */

    public abstract AbstractMethodError getInstanceOfJavaLangAbstractMethodError();

    public abstract AssertionError getInstanceOfJavaLangAssertionError();

    public abstract BootstrapMethodError getInstanceOfJavaLangBootstrapMethodError();

    public abstract ClassCircularityError getInstanceOfJavaLangClassCircularityError();

    public abstract ClassFormatError getInstanceOfJavaLangClassFormatError();

    public abstract Error getInstanceOfJavaLangError();

    public abstract ExceptionInInitializerError getInstanceOfJavaLangExceptionInInitializerError();

    public abstract IllegalAccessError getInstanceOfJavaLangIllegalAccessError();

    public abstract IncompatibleClassChangeError getInstanceOfJavaLangIncompatibleClassChangeError();

    public abstract InstantiationError getInstanceOfJavaLangInstantiationError();

    public abstract InternalError getInstanceOfJavaLangInternalError();

    public abstract LinkageError getInstanceOfJavaLangLinkageError();

    public abstract NoClassDefFoundError getInstanceOfJavaLangNoClassDefFoundError();

    public abstract NoSuchFieldError getInstanceOfJavaLangNoSuchFieldError();

    public abstract NoSuchMethodError getInstanceOfJavaLangNoSuchMethodError();

    public abstract OutOfMemoryError getInstanceOfJavaLangOutOfMemoryError();

    public abstract StackOverflowError getInstanceOfJavaLangStackOverflowError();

    public abstract ThreadDeath getInstanceOfJavaLangThreadDeath();

    public abstract UnknownError getInstanceOfJavaLangUnknownError();

    public abstract UnsatisfiedLinkError getInstanceOfJavaLangUnsatisfiedLinkError();

    public abstract UnsupportedClassVersionError getInstanceOfJavaLangUnsupportedClassVersionError();

    public abstract VerifyError getInstanceOfJavaLangVerifyError();

    public abstract VirtualMachineError getInstanceOfJavaLangVirtualMachineError();

    /* * * Annotations * * */

    public abstract Deprecated getInstanceOfJavaLangDeprecated();

    public abstract FunctionalInterface getInstanceOfJavaLangFunctionalInterface();

    public abstract Override getInstanceOfJavaLangOverride();

    public abstract SafeVarargs getInstanceOfJavaLangSafeVarargs();

    public abstract SuppressWarnings getInstanceOfJavaLangSuppressWarnings();

}
