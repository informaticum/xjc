package de.informaticum.xjc.ast.types.generics;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class CWithTypeParameters<A extends AutoCloseable,
                                          C extends CharSequence,
                                          AC extends AutoCloseable & CharSequence,
                                          SA extends String & AutoCloseable,
                                          ANYCOMP extends Comparable<?>,
                                          EXTCOMP extends Comparable<? extends Supplier<String>>,
                                          SUPCOMP extends Comparable<? super Supplier<String>>,
                                          ANYCOMPSUP extends Comparable<? super Supplier<?>>,
                                          EXTCOMPSUP extends Comparable<? super Supplier<? extends AutoCloseable>>,
                                          SUPCOMPSUP extends Comparable<? super Supplier<? super AutoCloseable>>,
                                          ANYMAP extends Map<?,?>,
                                          EXTMAP extends Map<?,? extends Supplier<String>>,
                                          SUPMAP extends Map<?,? super Supplier<String>>,
                                          ANYMAPSUP extends Map<?,? super Supplier<?>>,
                                          EXTMAPSUP extends Map<?,? super Supplier<? extends AutoCloseable>>,
                                          SUPMAPSUP extends Map<?,? super Supplier<? super AutoCloseable>>,
                                          I extends Comparable<Integer>,
                                          CON extends Consumer<? extends SUPMAPSUP>,
                                          X,
                                          BYLATERXXX extends XXX,
                                          XXX extends X,
                                          Boolean extends Byte>
{

    public abstract class Nested<N extends X> {
        public abstract I returnSomeI();
        public abstract N returnSomeN();
        public abstract X returnSomeX();
    }

    public <FOO extends String & AutoCloseable> CWithTypeParameters(final FOO foo, final Boolean bool, final Supplier <? extends BYLATERXXX> sup) {
    }

    public abstract <FOO extends String & AutoCloseable> CWithTypeParameters factory(final FOO foo, final Boolean bool, final Supplier <? extends BYLATERXXX> sup);

    public abstract Boolean bool();

    public abstract A foo(Supplier<A> closable);

    public abstract void foo(Consumer<A> closable);

    public abstract A foo(Function<A, A> closable);

    public abstract A fooPECS(Supplier<? extends A> closable);

    public abstract void fooPECS(Consumer<? super A> closable);

    public abstract A fooPECS(Function<? super A, ? extends A> closable);

    public abstract <T extends A> T bar(Supplier<T> closable);

    public abstract <T extends A> void bar(Consumer<T> closable);

    public abstract <T extends A> T bar(Function<T, T> closable);

    public abstract <T extends A> T barPECS(Supplier<? extends T> closable);

    public abstract <T extends A> void barPECS(Consumer<? super T> closable);

    public abstract <T extends A> T barPECS(Function<? super T, ? extends T> closable);

    public abstract <X> X typeParameterOfMethodHidesParameterOfClass();

    public abstract BYLATERXXX[] oneDimensionalArray();

    public abstract BYLATERXXX[][] twoDimensionalArray();

    public abstract List<BYLATERXXX[]> oneDimensionalArrayList();

    public abstract List<BYLATERXXX[][]> twoDimensionalArrayList();

    public abstract Supplier<? extends BYLATERXXX[]> oneDimensionalArraySupplier();

    public abstract Supplier<? extends BYLATERXXX[][]> twoDimensionalArraySupplier();

    public abstract Consumer<? super BYLATERXXX[]> oneDimensionalArrayConsumer();

    public abstract Consumer<? super BYLATERXXX[][]> twoDimensionalArrayConsumer();

    public abstract <B extends A, D extends C, T extends String & AutoCloseable> T foobarfoobar(B closable, final C sequence);

}
