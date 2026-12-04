import type {Metadata} from "next";
import type {ReactNode} from "react";
import "./globals.css";
export const metadata:Metadata={title:"Publify | One platform. Every channel. Complete control.",description:"Social media publishing, analytics, reporting, and team operations in one workspace."};
export default function RootLayout({children}:{children:ReactNode}){return <html lang="en"><body>{children}</body></html>;}
