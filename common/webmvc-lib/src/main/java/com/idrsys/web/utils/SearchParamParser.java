package com.idrsys.web.utils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.*;
import java.net.URLDecoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SearchParamParser {
    private static Logger logger = LoggerFactory.getLogger(SearchParamParser.class);

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static Map<String, Set<String>> parse(final String searchParam) {
        logger.debug("searchParam = {}", searchParam);

        if (ObjectUtils.isEmpty(searchParam))
            return new HashMap<>();

        String[] params = searchParam.split(",");
        return Arrays.stream(params)
                .map(param -> {
                    try {
                        return URLDecoder.decode(param, "utf8").split("=", -1);
                    } catch(Exception ex) {
                        throw new RuntimeException(ex.getMessage());
                    }
                })
                .filter(keyval -> keyval != null && keyval.length == 2)
                .collect(
                        Collectors.toMap(
                                keyVal -> keyVal[0],
                                keyVal -> {
                                    if (StringUtils.isNotEmpty(keyVal[1]))
                                        return Collections.singleton(keyVal[1]);
                                    else
                                        return Collections.emptySet();
                                },
                                (Set<String> a, Set<String> b) -> {
                                    Set<String> m = new HashSet<>(b);
                                    m.addAll(a);
                                    return m;
                                }
                        )
                );
    }

    public static Map<String, Set<String>> parseWithoutEmpty(final String searchParam) {
        logger.debug("searchParam = {}", searchParam);

        if (ObjectUtils.isEmpty(searchParam))
            return new HashMap<>();

        String[] params = searchParam.split(",");
        return Arrays.stream(params).map(
                param -> {
                    try {
                        return URLDecoder.decode(param, "utf8").split("=", -1);
                    } catch(Exception ex) {
                        throw new RuntimeException(ex.getMessage());
                    }
                }
        ).filter(
                keyval -> keyval != null && keyval.length == 2 && !ObjectUtils.isEmpty(keyval[0]) && !ObjectUtils.isEmpty(keyval[1])
        ).collect(
                Collectors.toMap(keyVal -> keyVal[0],
                        keyVal -> Collections.singleton(keyVal[1]),
                        (Set<String> a, Set<String> b) -> {
                            Set<String> m = new HashSet<>(b);
                            m.addAll(a);
                            return m;
                        }
                )
        );
    }

    public static <T> T parseToSearchDto(final String searchParam, Class<T> requiredType) throws IllegalAccessException, InstantiationException, NoSuchMethodException, InvocationTargetException {
        Map<String, Set<String>> paramMap = parse(searchParam);

//        T searchDto = requiredType.newInstance();
        Constructor<T> constructor = requiredType.getConstructor();
        T searchDto = constructor.newInstance();
//        Field[] fields = requiredType.getFields();
        Method[] methods = requiredType.getDeclaredMethods();
        paramMap.forEach((key, val) -> {
            Method m = findSetter(methods, key);
            if (m != null) {
                try {
                    Type[] typeParameters = m.getGenericParameterTypes();
                    if (typeParameters[0] instanceof ParameterizedType) {
                        ParameterizedType paramType = (ParameterizedType)typeParameters[0];
                        if (paramType.getRawType() == List.class || paramType.getRawType() == Set.class) {
                            Object paramValue = getParamValue(val, paramType);

                            m.invoke(searchDto, paramValue);
                        }
                    } else {
                            m.invoke(searchDto, createValueObject(typeParameters[0], val));
                    }
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                }
            } else {
                Field field = findField(requiredType.getDeclaredFields(), key);
                if (field != null) {
                    try {
                        field.setAccessible(true);
                        Type propertyType = field.getGenericType();
                        if (propertyType instanceof ParameterizedType) {
                            ParameterizedType paramType = (ParameterizedType)propertyType;
                            if (paramType.getRawType() == List.class || paramType.getRawType() == Set.class) {
                                Object paramValue = getParamValue(val, paramType);

                                field.set(searchDto, paramValue);
                            }
                        } else {
                            field.set(searchDto, createValueObject(propertyType, val));
                        }
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            }
//            fields
        });

        return searchDto;
    }

    private static Object getParamValue(Set<String> val, ParameterizedType paramType) {
        Function<String, ?> converter = createValueConverter(paramType.getActualTypeArguments()[0]);
        Object paramValue = null;
        if (paramType.getRawType() == List.class) {
            paramValue = val.stream()
                    .filter(StringUtils::isNotEmpty)
                    .map(converter::apply)
                    .collect(Collectors.toList());
        } else {
            paramValue = val.stream()
                    .filter(StringUtils::isNotEmpty)
                    .map(converter::apply)
                    .collect(Collectors.toSet());
        }
        return paramValue;
    }

    private static Function<String, ?> createValueConverter(Type type) {
        if (type.getTypeName().equals("int") || type == Integer.class) {
            return Integer::valueOf;
        } else if (type.getTypeName().equals("float") || type == Float.class) {
            return Float::valueOf;
        } else if (type.getTypeName().equals("double") || type == Double.class) {
            return Double::valueOf;
        } else if (type.getTypeName().equals("long") || type == Long.class) {
            return Long::valueOf;
        } else if (type.getTypeName().equals("boolean") || type == Boolean.class) {
            return Boolean::valueOf;
        } else if (type == Date.class) {
            return java.sql.Date::valueOf;
        } else if (type == LocalDate.class) {
            return LocalDate::parse;
        } else if (type == LocalTime.class) {
            return LocalTime::parse;
        } else if (type == LocalDateTime.class) {
            return LocalDateTime::parse;
        } else if (type == String.class) {
            return val -> val;
        }

        return null;
    }

    private static Object createValueObject(Type type, Set<String> values) {
        if (type.getTypeName().equals("int") || type == Integer.class) {
            return CollectionUtils.isEmpty(values) ? null : Integer.valueOf(values.toArray()[0].toString());
        } else if (type.getTypeName().equals("float") || type == Float.class) {
            return CollectionUtils.isEmpty(values) ? null : Float.valueOf(values.toArray()[0].toString());
        } else if (type.getTypeName().equals("double") || type == Double.class) {
            return CollectionUtils.isEmpty(values) ? null : Double.valueOf(values.toArray()[0].toString());
        } else if (type.getTypeName().equals("long") || type == Long.class) {
            return CollectionUtils.isEmpty(values) ? null : Long.valueOf(values.toArray()[0].toString());
        } else if (type.getTypeName().equals("boolean") || type == Boolean.class) {
            return CollectionUtils.isEmpty(values) ? null : Boolean.valueOf(values.toArray()[0].toString());
        } else if (type == Date.class) {
            return CollectionUtils.isEmpty(values) ? null : java.sql.Date.valueOf(values.toArray()[0].toString());
        } else if (type == LocalDate.class) {
            return CollectionUtils.isEmpty(values) ? null : LocalDate.parse(values.toArray()[0].toString(), DATE_FORMATTER);
        } else if (type == LocalTime.class) {
            return CollectionUtils.isEmpty(values) ? null : LocalTime.parse(values.toArray()[0].toString(), TIME_FORMATTER);
        } else if (type == LocalDateTime.class) {
            return CollectionUtils.isEmpty(values) ? null : LocalDateTime.parse(values.toArray()[0].toString(), DATETIME_FORMATTER);
        } else if (type == String.class) {
            return CollectionUtils.isEmpty(values) ? "" : values.toArray()[0].toString();
        } else if (type == Integer[].class) {
            return values.stream()
                    .map(Integer::valueOf)
                    .toArray(Integer[]::new);
        } else if (type == Long[].class) {
            return values.stream()
                    .map(Long::valueOf)
                    .toArray(Long[]::new);
        } else if (type == Float[].class) {
            return values.stream()
                    .map(Float::valueOf)
                    .toArray(Float[]::new);
        } else if (type == Double[].class) {
            return values.stream()
                    .map(Double::valueOf)
                    .toArray(Double[]::new);
        } else if (type == Boolean[].class) {
            return values.stream()
                    .map(Boolean::valueOf)
                    .toArray(Boolean[]::new);
        } else if (type == String[].class) {
            return values.toArray(new String[values.size()]);
        }

        return null;
    }

    private static Method findSetter(Method[] methods, String name) {
        String propName = null;
        for (Method m : methods) {
            if (!m.getName().startsWith("set")) continue;

            propName = m.getName().substring(3);
            if (propName.equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }

    private static Field findField(Field[] fields, String name) {
        for (Field f : fields) {
            if (f.getName().equals(name)) {
                return f;
            }
        }
        return null;
    }
}
