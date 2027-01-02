package de.mossgrabers.controller.ableton.push.support;

import de.mossgrabers.framework.controller.color.ColorEx;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * Creates mocks for the interfaces between the controller code and Bitwig. The methods which
 * matter for the tests are implemented by a behaviour object. All others do nothing and return a
 * neutral value: 0, false, an empty text or list, or another mock.
 */
final class DefaultMock
{
    /** All banks on the Push have 8 items per page. */
    private static final int PAGE_SIZE = 8;


    private DefaultMock ()
    {
        // Utility class
    }


    static <T> T of (final Class<T> type)
    {
        return of (type, new Object ());
    }


    /**
     * Create a mock.
     *
     * @param type The interface to implement
     * @param behaviour Its methods are called, if they have the same name and parameters
     * @return The mock
     */
    static <T> T of (final Class<T> type, final Object behaviour)
    {
        final Map<Method, Object> nested = new HashMap<> ();
        final InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass () == Object.class)
                return callObjectMethod (type, proxy, method, args);

            final Method implementation = find (behaviour, method);
            if (implementation != null)
            {
                try
                {
                    return implementation.invoke (behaviour, args);
                }
                catch (final InvocationTargetException ex)
                {
                    throw ex.getCause ();
                }
            }

            if (method.isDefault ())
                return InvocationHandler.invokeDefault (proxy, method, args);

            // Always return the same nested mock
            if (!nested.containsKey (method))
                nested.put (method, "getPageSize".equals (method.getName ()) ? Integer.valueOf (PAGE_SIZE) : neutralValue (getReturnType (type, method)));
            return nested.get (method);
        };
        return type.cast (Proxy.newProxyInstance (DefaultMock.class.getClassLoader (), new Class<?> []
        {
            type
        }, handler));
    }


    private static Method find (final Object behaviour, final Method method)
    {
        if (behaviour.getClass () == Object.class)
            return null;
        try
        {
            final Method implementation = behaviour.getClass ().getMethod (method.getName (), method.getParameterTypes ());
            implementation.setAccessible (true);
            return implementation;
        }
        catch (final NoSuchMethodException ex)
        {
            return null;
        }
    }


    private static Object callObjectMethod (final Class<?> type, final Object proxy, final Method method, final Object [] args)
    {
        return switch (method.getName ())
        {
            case "equals" -> Boolean.valueOf (proxy == args[0]);
            case "hashCode" -> Integer.valueOf (System.identityHashCode (proxy));
            default -> "DefaultMock of " + type.getSimpleName ();
        };
    }


    /**
     * Get the return type of a method. Looks up generic types, e.g. the item of a parameter bank is a
     * parameter.
     */
    private static Class<?> getReturnType (final Class<?> type, final Method method)
    {
        if (!(method.getGenericReturnType () instanceof final TypeVariable<?> variable))
            return method.getReturnType ();
        final Type resolved = resolve (type, variable);
        return resolved instanceof final Class<?> resolvedClass ? resolvedClass : method.getReturnType ();
    }


    private static Type resolve (final Class<?> type, final TypeVariable<?> variable)
    {
        for (final Type parent: type.getGenericInterfaces ())
        {
            final Class<?> parentClass = (Class<?>) (parent instanceof final ParameterizedType parameterized ? parameterized.getRawType () : parent);
            final Type found = parentClass == variable.getGenericDeclaration () ? variable : resolve (parentClass, variable);
            if (found == null)
                continue;
            // The parent might only pass on its own type variable
            final int index = List.of (parentClass.getTypeParameters ()).indexOf (found);
            return index >= 0 && parent instanceof final ParameterizedType parameterized ? parameterized.getActualTypeArguments ()[index] : found;
        }
        return null;
    }


    private static Object neutralValue (final Class<?> type)
    {
        if (type == void.class)
            return null;
        if (type.isPrimitive ())
            return Array.get (Array.newInstance (type, 1), 0);
        if (type == String.class)
            return "";
        if (type == Optional.class)
            return Optional.empty ();
        if (type == List.class)
            return List.of ();
        if (type == ColorEx.class)
            return ColorEx.BLACK;
        if (type.isArray ())
            return Array.newInstance (type.getComponentType (), 0);
        if (type.isEnum ())
            return type.getEnumConstants ()[0];
        return type.isInterface () ? of (type) : null;
    }
}
