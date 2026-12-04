import "react-native-url-polyfill/auto";
import {createClient as createSupabaseClient} from "@supabase/supabase-js";
import * as SecureStore from "expo-secure-store";

const secureStorage={
  getItem:(key:string)=>SecureStore.getItemAsync(key),
  setItem:(key:string,value:string)=>SecureStore.setItemAsync(key,value),
  removeItem:(key:string)=>SecureStore.deleteItemAsync(key)
};

let client:ReturnType<typeof createSupabaseClient>|undefined;
export function getSupabaseClient(){
  const url=process.env.EXPO_PUBLIC_SUPABASE_URL;
  const key=process.env.EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY;
  if(!url||!key) throw new Error("Publify Supabase is not configured.");
  client??=createSupabaseClient(url,key,{auth:{storage:secureStorage,autoRefreshToken:true,persistSession:true,detectSessionInUrl:false}});
  return client;
}
