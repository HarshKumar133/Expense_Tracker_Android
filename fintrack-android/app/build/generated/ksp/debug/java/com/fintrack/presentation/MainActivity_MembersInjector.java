package com.fintrack.presentation;

import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import io.github.jan.supabase.gotrue.Auth;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<Auth> authProvider;

  public MainActivity_MembersInjector(Provider<Auth> authProvider) {
    this.authProvider = authProvider;
  }

  public static MembersInjector<MainActivity> create(Provider<Auth> authProvider) {
    return new MainActivity_MembersInjector(authProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectAuth(instance, authProvider.get());
  }

  @InjectedFieldSignature("com.fintrack.presentation.MainActivity.auth")
  public static void injectAuth(MainActivity instance, Auth auth) {
    instance.auth = auth;
  }
}
