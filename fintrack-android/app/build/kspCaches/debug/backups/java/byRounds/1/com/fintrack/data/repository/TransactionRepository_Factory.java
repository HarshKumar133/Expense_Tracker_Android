package com.fintrack.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.github.jan.supabase.gotrue.Auth;
import io.github.jan.supabase.postgrest.Postgrest;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class TransactionRepository_Factory implements Factory<TransactionRepository> {
  private final Provider<Postgrest> postgrestProvider;

  private final Provider<Auth> authProvider;

  public TransactionRepository_Factory(Provider<Postgrest> postgrestProvider,
      Provider<Auth> authProvider) {
    this.postgrestProvider = postgrestProvider;
    this.authProvider = authProvider;
  }

  @Override
  public TransactionRepository get() {
    return newInstance(postgrestProvider.get(), authProvider.get());
  }

  public static TransactionRepository_Factory create(Provider<Postgrest> postgrestProvider,
      Provider<Auth> authProvider) {
    return new TransactionRepository_Factory(postgrestProvider, authProvider);
  }

  public static TransactionRepository newInstance(Postgrest postgrest, Auth auth) {
    return new TransactionRepository(postgrest, auth);
  }
}
