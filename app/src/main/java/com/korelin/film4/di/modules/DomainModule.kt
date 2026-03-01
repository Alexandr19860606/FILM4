package com.korelin.film4.di.modules

import com.korelin.film4.domain.Interactor
import com.korelin.film4.domain.InteractorImpl
import dagger.Binds
import dagger.Module
import javax.inject.Singleton

@Module
abstract class DomainModule {

    @Binds
    @Singleton
    abstract fun bindInteractor(interactorImpl: InteractorImpl): Interactor
}