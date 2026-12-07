package me.owdding.lib.utils

import java.util.concurrent.ConcurrentHashMap

public interface MemoizeExtractor {
    public fun cacheType(): Any?
}

public object MemoizeUtil {
    public val <Type> Type?.key: Any? get() = if (this is MemoizeExtractor) this.cacheType() else this

    public data class Holder<Type>(val value: Type)

    public fun <Arg, Result> memoize(function: (Arg) -> Result): (Arg) -> Result =
        object : Function1<Arg, Result> {
            private val cache = ConcurrentHashMap<Holder<out Any?>, Holder<Result>>()

            override fun invoke(p1: Arg): Result {
                return this.cache.computeIfAbsent(Holder(p1.key)) {
                    Holder(function.invoke(p1))
                }.value
            }

            override fun toString(): String {
                return "memoize/1[function=" + function + ", size=" + this.cache.size + "]"
            }
        }

    public fun <First, Second, Result> memoize(function: (First, Second) -> Result): (First, Second) -> Result =
        object : Function2<First, Second, Result> {
            private val cache = ConcurrentHashMap<Pair<Any?, Any?>, Holder<Result>>()

            override fun invoke(p1: First, p2: Second): Result {
                return this.cache.computeIfAbsent(Pair(p1.key, p2.key)) { (_, _) ->
                    Holder(function.invoke(p1, p2))
                }.value
            }

            override fun toString(): String {
                return "memoize/2[function=" + function + ", size=" + this.cache.size + "]"
            }
        }

    public fun <First, Second, Third, Result> memoize(function: (First, Second, Third) -> Result): (First, Second, Third) -> Result =
        object : Function3<First, Second, Third, Result> {
            private val cache = ConcurrentHashMap<Triple<Any?, Any?, Any?>, Holder<Result>>()

            override fun invoke(p1: First, p2: Second, p3: Third): Result {
                return this.cache.computeIfAbsent(Triple(p1.key, p2.key, p3.key)) { _ ->
                    Holder(function.invoke(p1, p2, p3))
                }.value
            }

            override fun toString(): String {
                return "memoize/3[function=" + function + ", size=" + this.cache.size + "]"
            }
        }

    private data class Quadruple(
        val p1: Any?,
        val p2: Any?,
        val p3: Any?,
        val p4: Any?,
    )

    public fun <First, Second, Third, Fourth, Result> memoize(function: (First, Second, Third, Fourth) -> Result): (First, Second, Third, Fourth) -> Result =
        object : Function4<First, Second, Third, Fourth, Result> {
            private val cache = ConcurrentHashMap<Quadruple, Holder<Result>>()

            override fun invoke(p1: First, p2: Second, p3: Third, p4: Fourth): Result {
                return this.cache.computeIfAbsent(Quadruple(p1.key, p2.key, p3.key, p4.key)) { _ ->
                    Holder(function.invoke(p1, p2, p3, p4))
                }.value
            }

            override fun toString(): String {
                return "memoize/4[function=" + function + ", size=" + this.cache.size + "]"
            }
        }

    private data class Quintuple(
        val p1: Any?,
        val p2: Any?,
        val p3: Any?,
        val p4: Any?,
        val p5: Any?,
    )

    public fun <First, Second, Third, Fourth, Fifth, Result> memoize(function: (First, Second, Third, Fourth, Fifth) -> Result): (First, Second, Third, Fourth, Fifth) -> Result =
        object : Function5<First, Second, Third, Fourth, Fifth, Result> {
            private val cache = ConcurrentHashMap<Quintuple, Holder<Result>>()

            override fun invoke(p1: First, p2: Second, p3: Third, p4: Fourth, p5: Fifth): Result {
                return this.cache.computeIfAbsent(Quintuple(p1.key, p2.key, p3.key, p4.key, p5.key)) { _ ->
                    Holder(function.invoke(p1, p2, p3, p4, p5))
                }.value
            }

            override fun toString(): String {
                return "memoize/5[function=" + function + ", size=" + this.cache.size + "]"
            }
        }

    private data class Sextuple(
        val p1: Any?,
        val p2: Any?,
        val p3: Any?,
        val p4: Any?,
        val p5: Any?,
        val p6: Any?,
    )

    public fun <First, Second, Third, Fourth, Fifth, Sixth, Result> memoize(function: (First, Second, Third, Fourth, Fifth, Sixth) -> Result): (First, Second, Third, Fourth, Fifth, Sixth) -> Result =
        object : Function6<First, Second, Third, Fourth, Fifth, Sixth, Result> {
            private val cache = ConcurrentHashMap<Sextuple, Holder<Result>>()

            override fun invoke(p1: First, p2: Second, p3: Third, p4: Fourth, p5: Fifth, p6: Sixth): Result {
                return this.cache.computeIfAbsent(Sextuple(p1.key, p2.key, p3.key, p4.key, p5.key, p6.key)) { _ ->
                    Holder(function.invoke(p1, p2, p3, p4, p5, p6))
                }.value
            }

            override fun toString(): String {
                return "memoize/6[function=" + function + ", size=" + this.cache.size + "]"
            }
        }

}
