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
public final class BudgetRepository_Factory implements Factory<BudgetRepository> {
  private final Provider<Postgrest> postgrestProvider;

  private final Provider<Auth> authProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  public BudgetRepository_Factory(Provider<Postgrest> postgrestProvider,
      Provider<Auth> authProvider, Provider<TransactionRepository> transactionRepositoryProvider) {
    this.postgrestProvider = postgrestProvider;
    this.authProvider = authProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public BudgetRepository get() {
    return newInstance(postgrestProvider.get(), authProvider.get(), transactionRepositoryProvider.get());
  }

  public static BudgetRepository_Factory create(Provider<Postgrest> postgrestProvider,
      Provider<Auth> authProvider, Provider<TransactionRepository> transactionRepositoryProvider) {
    return new BudgetRepository_Factory(postgrestProvider, authProvider, transactionRepositoryProvider);
  }

  public static BudgetRepository newInstance(Postgrest postgrest, Auth auth,
      TransactionRepository transactionRepository) {
    return new BudgetRepository(postgrest, auth, transactionRepository);
  }
}
