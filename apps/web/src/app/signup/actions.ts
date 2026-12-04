"use server";
import {headers} from "next/headers";
import {redirect} from "next/navigation";
import {createClient} from "@/lib/supabase/server";
export async function signUpWithPassword(formData:FormData){const email=String(formData.get("email")??"").trim();const password=String(formData.get("password")??"");if(!email||!password)redirect("/signup?error=missing-fields");const origin=(await headers()).get("origin")??process.env.NEXT_PUBLIC_SITE_URL;if(!origin)throw new Error("Set NEXT_PUBLIC_SITE_URL or provide a request origin.");const supabase=await createClient();const{error}=await supabase.auth.signUp({email,password,options:{emailRedirectTo:new URL("/auth/callback?next=%2Fapp",origin).toString()}});if(error)redirect("/signup?error=registration-failed");redirect("/signup?sent=1");}
