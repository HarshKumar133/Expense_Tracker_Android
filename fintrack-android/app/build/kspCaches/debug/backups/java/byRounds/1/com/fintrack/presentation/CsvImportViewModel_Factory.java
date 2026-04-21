package com.fintrack.presentation;

import android.content.Context;
import com.fintrack.data.repository.AccountRepository;
import com.fintrack.data.repository.CsvImportRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class CsvImportViewModel_Factory implements Factory<CsvImportViewModel> {
  private final Provider<CsvImportRepository> csvImportRepositoryProvider;

  private final Provider<AccountRepository> accountRepositoryProvider;

  private final Provider<Context> contextProvider;

  public CsvImportViewModel_Factory(Provider<CsvImportRepository> csvImportRepositoryProvider,
      Provider<AccountRepository> accountRepositoryProvider, Provider<Context> contextProvider) {
    this.csvImportRepositoryProvider = csvImportRepositoryProvider;
    this.accountRepositoryProvider = accountRepositoryProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public CsvImportViewModel get() {
    return newInstance(csvImportRepositoryProvider.get(), accountRepositoryProvider.get(), contextProvider.get());
  }

  public static CsvImportViewModel_Factory create(
      Provider<CsvImportRepository> csvImportRepositoryProvider,
      Provider<AccountRepository> accountRepositoryProvider, Provider<Context> contextProvider) {
    return new CsvImportViewModel_Factory(csvImportRepositoryProvider, accountRepositoryProvider, contextProvider);
  }

  public static CsvImportViewModel newInstance(CsvImportRepository csvImportRepository,
      AccountRepository accountRepository, Context context) {
    return new CsvImportViewModel(csvImportRepository, accountRepository, context);
  }
}
