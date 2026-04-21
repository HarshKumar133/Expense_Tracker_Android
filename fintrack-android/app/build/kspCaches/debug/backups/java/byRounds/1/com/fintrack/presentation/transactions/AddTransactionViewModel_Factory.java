package com.fintrack.presentation.transactions;

import android.content.Context;
import com.fintrack.data.repository.AccountRepository;
import com.fintrack.data.repository.CategoryRepository;
import com.fintrack.data.repository.ReceiptRepository;
import com.fintrack.data.repository.TransactionRepository;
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
public final class AddTransactionViewModel_Factory implements Factory<AddTransactionViewModel> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<CategoryRepository> categoryRepositoryProvider;

  private final Provider<AccountRepository> accountRepositoryProvider;

  private final Provider<ReceiptRepository> receiptRepositoryProvider;

  private final Provider<Context> contextProvider;

  public AddTransactionViewModel_Factory(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<CategoryRepository> categoryRepositoryProvider,
      Provider<AccountRepository> accountRepositoryProvider,
      Provider<ReceiptRepository> receiptRepositoryProvider, Provider<Context> contextProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.categoryRepositoryProvider = categoryRepositoryProvider;
    this.accountRepositoryProvider = accountRepositoryProvider;
    this.receiptRepositoryProvider = receiptRepositoryProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public AddTransactionViewModel get() {
    return newInstance(transactionRepositoryProvider.get(), categoryRepositoryProvider.get(), accountRepositoryProvider.get(), receiptRepositoryProvider.get(), contextProvider.get());
  }

  public static AddTransactionViewModel_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<CategoryRepository> categoryRepositoryProvider,
      Provider<AccountRepository> accountRepositoryProvider,
      Provider<ReceiptRepository> receiptRepositoryProvider, Provider<Context> contextProvider) {
    return new AddTransactionViewModel_Factory(transactionRepositoryProvider, categoryRepositoryProvider, accountRepositoryProvider, receiptRepositoryProvider, contextProvider);
  }

  public static AddTransactionViewModel newInstance(TransactionRepository transactionRepository,
      CategoryRepository categoryRepository, AccountRepository accountRepository,
      ReceiptRepository receiptRepository, Context context) {
    return new AddTransactionViewModel(transactionRepository, categoryRepository, accountRepository, receiptRepository, context);
  }
}
