package com.fintrack.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.github.jan.supabase.gotrue.Auth;
import io.github.jan.supabase.storage.Storage;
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
public final class ReceiptRepository_Factory implements Factory<ReceiptRepository> {
  private final Provider<Storage> storageProvider;

  private final Provider<Auth> authProvider;

  public ReceiptRepository_Factory(Provider<Storage> storageProvider, Provider<Auth> authProvider) {
    this.storageProvider = storageProvider;
    this.authProvider = authProvider;
  }

  @Override
  public ReceiptRepository get() {
    return newInstance(storageProvider.get(), authProvider.get());
  }

  public static ReceiptRepository_Factory create(Provider<Storage> storageProvider,
      Provider<Auth> authProvider) {
    return new ReceiptRepository_Factory(storageProvider, authProvider);
  }

  public static ReceiptRepository newInstance(Storage storage, Auth auth) {
    return new ReceiptRepository(storage, auth);
  }
}
