package com.wsr.knist.scope.annotation

@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.SOURCE)
annotation class ScopeOpDefault(val value: String)
