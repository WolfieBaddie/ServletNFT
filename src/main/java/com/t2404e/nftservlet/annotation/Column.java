package com.t2404e.nftservlet.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
@Retention(RetentionPolicy.RUNTIME)
public @interface Column {
    String name();
    String type();
    boolean insertable() default true;
    boolean updatable() default true;
}