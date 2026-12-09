package me.owdding.lib.utils

import me.owdding.lib.MeowddingLib
import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

public fun <Owner, Key, Type> boundLazy(key: () -> Key, constructor: () -> Type): BoundLazy<Owner, Key, Type> = BoundLazy<Owner, _, _>(key, constructor)

public fun <Owner, Type> repoBoundLazy(constructor: () -> Type): BoundLazy<Owner, Int, Type> = BoundLazy({ MeowddingLib.repoGeneration }, constructor)

@ConsistentCopyVisibility
public data class BoundLazy<Owner, out Key, out Type> internal constructor(val key: () -> Key, val constructor: () -> Type) :
    PropertyDelegateProvider<Owner, BoundLazy<Owner, Key, Type>>, ReadOnlyProperty<Owner, Type> {
    @Suppress("ClassName")
    private data object UNINITIALIZED_VALUE

    private var value: Any? = UNINITIALIZED_VALUE
    private var keyValue: Any? = UNINITIALIZED_VALUE

    override fun provideDelegate(thisRef: Owner, property: KProperty<*>): BoundLazy<Owner, Key, Type> = this
    override fun getValue(thisRef: Owner, property: KProperty<*>): Type {
        if (keyValue != key()) synchronized(this) {
            keyValue = key()
            val typedValue = constructor()
            this.value = typedValue
            return typedValue
        }

        val value = this.value
        if (value !== UNINITIALIZED_VALUE) {
            @Suppress("UNCHECKED_CAST")
            return value as Type
        }

        throw IllegalStateException("")
    }

}
