package reflection;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

public final class ObjectRenderer {

    public String render(Object value) {
        StringBuilder out = new StringBuilder();
        for (Field field : value.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                out.append(field.getName())
                        .append('=')
                        .append(field.get(value))
                        .append(System.lineSeparator());
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        return out.toString();
    }

    public Object invoke(Object target, String methodName, Object... args) {
        Class<?>[] types = Arrays.stream(args).map(Object::getClass).toArray(Class[]::new);
        try {
            Method method = target.getClass().getMethod(methodName, types);
            return method.invoke(target, args);
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(
                    e.getCause().getMessage(), e.getCause());
        }
    }
}