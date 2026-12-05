package com.restaurant.audit;

import java.lang.annotation.*;

/** Marks a successful business mutation for audit-log persistence. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Audited { }
