"use server";
import {headers} from "next/headers";
import {redirect} from "next/navigation";
import {createClient} from "@/lib/supabase/server";
async function getOrigin(){const origin=(await headers()).get("origin")??process.env.NEXT_PUBLIC_SITE_URL;if(!origin)throw new Error("Set NEXT_PUBLIC_SITE_URL or provide a request origin.");return origin;}
export async function signInWithPassword(formData:FormData){const email=String(formData.get("email")??"").trim();const password=String(formData.get("password")??"");if(!email||!password)redirect("/login?error=missing-fields");const supabase=await createClient();const{error}=await supabase.auth.signInWithPassword({email,password});if(error)redirect("/login?error=invalid-credentials");redirect("/app");}
export async function signInWithGoogle(){const supabase=await createClient();const origin=await getOrigin();const{data,error}=await supabase.auth.signInWithOAuth({provider:"google",options:{redirectTo:new URL("/auth/callback?next=%2Fapp",origin).toString()}});if(error||!data.url)redirect("/login?error=oauth");redirect(data.url);}
