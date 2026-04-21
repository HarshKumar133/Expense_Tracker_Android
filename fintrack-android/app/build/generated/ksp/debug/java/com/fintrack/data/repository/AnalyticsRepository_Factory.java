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
public final class AnalyticsRepository_Factory implements Factory<AnalyticsRepository> {
  private final Provider<Postgrest> postgrestProvider;

  private final Provider<Auth> authProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<CategoryRepository> categoryRepositoryProvider;

  public AnalyticsRepository_Factory(Provider<Postgrest> postgrestProvider,
      Provider<Auth> authProvider, Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<CategoryRepository> categoryRepositoryProvider) {
    this.postgrestProvider = postgrestProvider;
    this.authProvider = authProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.categoryRepositoryProvider = categoryRepositoryProvider;
  }

  @Override
  public AnalyticsRepository get() {
    return newInstance(postgrestProvider.get(), authProvider.get(), transactionRepositoryProvider.get(), categoryRepositoryProvider.get());
  }

  public static AnalyticsRepository_Factory create(Provider<Postgrest> postgrestProvider,
      Provider<Auth> authProvider, Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<CategoryRepository> categoryRepositoryProvider) {
    return new AnalyticsRepository_Factory(postgrestProvider, authProvider, transactionRepositoryProvider, categoryRepositoryProvider);
  }

  public static AnalyticsRepository newInstance(Postgrest postgrest, Auth auth,
      TransactionRepository transactionRepository, CategoryRepository categoryRepository) {
    return new AnalyticsRepository(postgrest, auth, transactionRepository, categoryRepository);
  }
}
