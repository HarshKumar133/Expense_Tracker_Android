package com.fintrack.data.notification;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class BudgetNotificationManager_Factory implements Factory<BudgetNotificationManager> {
  private final Provider<Context> contextProvider;

  public BudgetNotificationManager_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public BudgetNotificationManager get() {
    return newInstance(contextProvider.get());
  }

  public static BudgetNotificationManager_Factory create(Provider<Context> contextProvider) {
    return new BudgetNotificationManager_Factory(contextProvider);
  }

  public static BudgetNotificationManager newInstance(Context context) {
    return new BudgetNotificationManager(context);
  }
}
