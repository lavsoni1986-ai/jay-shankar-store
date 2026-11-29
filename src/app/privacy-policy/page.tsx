import type { Metadata } from "next";
import Link from "next/link";
import { ShieldCheck, Mail, Phone, MapPin, Globe, CheckCircle2, ExternalLink } from "lucide-react";
import { siteConfig } from "@/data/siteConfig";
import { getGeneralEnquiryUrl } from "@/lib/whatsapp";
import { StickyWhatsApp } from "@/components/ui/StickyWhatsApp";

export const metadata: Metadata = {
  title: "Privacy Policy — Jay Shankar Readymade Store",
  description:
    "Official Privacy Policy for Jay Shankar Readymade Store (Shahdol, Madhya Pradesh) covering our website and Android application (com.bharatos.jayshankarstore).",
  alternates: {
    canonical: `${siteConfig.url}/privacy-policy`,
  },
  robots: {
    index: true,
    follow: true,
  },
};

const EFFECTIVE_DATE = "November 29, 2026";

export default function PrivacyPolicyRoutePage() {
  const whatsappUrl = getGeneralEnquiryUrl();

  return (
    <div className="bg-[#F3EFE8] min-h-screen text-[#242426]">
      {/* Hero / Page Header */}
      <section className="bg-[#242426] text-[#F3EFE8] pt-10 pb-12 sm:pt-14 sm:pb-16 border-b border-[#39383B] relative overflow-hidden">
        <div
          className="absolute -top-24 right-0 w-96 h-96 bg-[#B77B50]/10 rounded-full blur-3xl pointer-events-none"
          aria-hidden="true"
        />

        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 relative z-10">
          <nav aria-label="Breadcrumb" className="mb-4">
            <ol className="flex items-center gap-2 text-xs text-[#D8C9B7]/70">
              <li>
                <Link href="/" className="hover:text-white transition-colors">
                  Home
                </Link>
              </li>
              <li aria-hidden="true">/</li>
              <li className="text-[#D4A37F] font-semibold" aria-current="page">
                Privacy Policy
              </li>
            </ol>
          </nav>

          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-[#39383B] border border-[#B77B50]/40 text-[#D4A37F] text-xs font-bold tracking-widest uppercase mb-4">
            <ShieldCheck size={14} className="text-[#B77B50]" aria-hidden="true" />
            <span>Official Privacy Policy</span>
          </div>

          <h1 className="text-3xl sm:text-4xl lg:text-5xl font-bold font-display text-white tracking-tight mb-4">
            Privacy Policy
          </h1>
          <p className="text-base sm:text-lg text-[#D8C9B7] leading-relaxed max-w-2xl">
            Transparency on how Jay Shankar Readymade Store handles information across our website and Android application.
          </p>
          <div className="mt-4 flex flex-wrap items-center gap-x-4 gap-y-1 text-xs text-[#D8C9B7]/80">
            <span>Effective Date: {EFFECTIVE_DATE}</span>
            <span aria-hidden="true">&bull;</span>
            <span>Applies to: Website &amp; Android App (com.bharatos.jayshankarstore)</span>
          </div>
        </div>
      </section>

      {/* Policy Content */}
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 sm:py-14 space-y-6">
        {/* Quick Summary Card */}
        <section
          aria-labelledby="summary-heading"
          className="bg-white border border-[#E3DED6] rounded-2xl p-6 sm:p-8 shadow-2xs"
        >
          <h2 id="summary-heading" className="text-xl font-bold font-display text-[#242426] mb-3">
            At a Glance
          </h2>
          <ul className="space-y-2.5 text-sm text-[#39383B] leading-relaxed">
            <li className="flex items-start gap-2.5">
              <CheckCircle2 size={16} className="text-[#B77B50] mt-0.5 shrink-0" aria-hidden="true" />
              <span>
                <strong>No customer accounts or online payments:</strong> You can browse our product catalogue without creating an account, logging in, or submitting payment details on the website.
              </span>
            </li>
            <li className="flex items-start gap-2.5">
              <CheckCircle2 size={16} className="text-[#B77B50] mt-0.5 shrink-0" aria-hidden="true" />
              <span>
                <strong>Client-side enquiry builder:</strong> Our Contact page WhatsApp Message Builder formats your message locally in your browser. It does not submit or save your enquiry fields to our web server or database.
              </span>
            </li>
            <li className="flex items-start gap-2.5">
              <CheckCircle2 size={16} className="text-[#B77B50] mt-0.5 shrink-0" aria-hidden="true" />
              <span>
                <strong>No third-party analytics or ad tracking:</strong> We do not use advertising SDKs, behavioral tracking pixels, or third-party analytics scripts on our website or Android app.
              </span>
            </li>
          </ul>
        </section>

        {/* Main Sections */}
        <article className="bg-white border border-[#E3DED6] rounded-2xl p-6 sm:p-8 shadow-2xs space-y-8 text-sm sm:text-base text-[#39383B] leading-relaxed">
          <section aria-labelledby="sec-intro">
            <h2 id="sec-intro" className="text-xl font-bold font-display text-[#242426] mb-2">
              1. Introduction and Scope
            </h2>
            <p>
              This Privacy Policy describes how <strong>Jay Shankar Readymade Store</strong> collects, uses, processes, and safeguards information when you visit our website (
              <a href="https://jay-shankar-store.vercel.app/" className="text-[#985E35] underline underline-offset-2 hover:text-[#242426]">
                https://jay-shankar-store.vercel.app/
              </a>
              ) or use our official Android Trusted Web Activity (TWA) application (package ID:{" "}
              <code className="text-xs sm:text-sm bg-[#F3EFE8] px-1.5 py-0.5 rounded border border-[#E3DED6]">
                com.bharatos.jayshankarstore
              </code>
              ).
            </p>
          </section>

          <section aria-labelledby="sec-business">
            <h2 id="sec-business" className="text-xl font-bold font-display text-[#242426] mb-2">
              2. Business Identity and Contact Information
            </h2>
            <p className="mb-3">
              The website and Android application are operated for wholesale and retail trade enquiries by:
            </p>
            <div className="bg-[#FAF8F5] border border-[#E3DED6] rounded-xl p-4 space-y-1.5 text-sm">
              <p><strong>Business Name:</strong> Jay Shankar Readymade Store</p>
              <p><strong>Location:</strong> Shahdol, Madhya Pradesh, India</p>
              <p>
                <strong>Support Email:</strong>{" "}
                <a href="mailto:jayshankarstore.shahdol@gmail.com" className="text-[#985E35] underline underline-offset-2 hover:text-[#242426]">
                  jayshankarstore.shahdol@gmail.com
                </a>
              </p>
              <p>
                <strong>Support Phone:</strong>{" "}
                <a href="tel:+917000766562" className="text-[#985E35] underline underline-offset-2 hover:text-[#242426]">
                  +91 7000766562
                </a>
              </p>
              <p>
                <strong>Website:</strong>{" "}
                <a href="https://jay-shankar-store.vercel.app/" className="text-[#985E35] underline underline-offset-2 hover:text-[#242426]">
                  https://jay-shankar-store.vercel.app/
                </a>
              </p>
            </div>
          </section>

          <section aria-labelledby="sec-collected">
            <h2 id="sec-collected" className="text-xl font-bold font-display text-[#242426] mb-2">
              3. Information Collected
            </h2>
            <p>
              Our website functions as a digital wholesale catalogue and enquiry storefront. We do not offer public user registration, customer login accounts, shopping carts, or online payment checkouts on the site. Accordingly, we do not collect customer passwords, bank account details, or payment card numbers through the website or Android app.
            </p>
          </section>

          <section aria-labelledby="sec-voluntary">
            <h2 id="sec-voluntary" className="text-xl font-bold font-display text-[#242426] mb-2">
              4. Information Voluntarily Provided by Customers
            </h2>
            <ul className="list-disc pl-5 space-y-2">
              <li>
                <strong>WhatsApp Message Builder (/contact):</strong> You may optionally enter your name, shop or firm name, city/district, product category, enquiry type, and additional notes. This form executes entirely in your browser to format a pre-filled WhatsApp message or copyable text. No form submission is sent to or stored by our web server or database.
              </li>
              <li>
                <strong>Direct Enquiries (WhatsApp, Phone, or Email):</strong> When you choose to message us on WhatsApp, call{" "}
                <span className="whitespace-nowrap">+91 7000766562</span>, or email{" "}
                <span className="whitespace-nowrap">jayshankarstore.shahdol@gmail.com</span>, we receive the contact details and business enquiry information you voluntarily share (such as your name, phone number, email address, shop details, and product requirements).
              </li>
            </ul>
          </section>

          <section aria-labelledby="sec-auto">
            <h2 id="sec-auto" className="text-xl font-bold font-display text-[#242426] mb-2">
              5. Automatically Collected Technical Information
            </h2>
            <ul className="list-disc pl-5 space-y-2">
              <li>
                <strong>Hosting &amp; Server Logs:</strong> Our website is hosted on Vercel. Like standard web servers, Vercel&apos;s infrastructure automatically receives technical request data—such as your IP address, browser or device user-agent, requested URL, referring page, and request timestamps—to deliver pages, maintain reliability, and protect against abuse.
              </li>
              <li>
                <strong>Local Browser Cache (PWA / Android TWA):</strong> Our service worker stores static branding assets and public catalogue pages in your device&apos;s browser Cache Storage to improve loading speed and offline resilience. No personal customer data is written to this cache, and you can clear it at any time via your browser or Android app storage settings.
              </li>
              <li>
                <strong>Cookies:</strong> We do not set advertising or analytics cookies for public visitors. An HTTP-only session cookie (<code className="text-xs bg-[#F3EFE8] px-1 py-0.5 rounded border border-[#E3DED6]">js_admin_session</code>) is used strictly for authorized store administrator authentication on <code className="text-xs bg-[#F3EFE8] px-1 py-0.5 rounded border border-[#E3DED6]">/admin</code> routes.
              </li>
              <li>
                <strong>Android App Permissions:</strong> The Android app (<code className="text-xs bg-[#F3EFE8] px-1 py-0.5 rounded border border-[#E3DED6]">com.bharatos.jayshankarstore</code>) runs as a Trusted Web Activity using your device&apos;s browser engine and does not request access to your device camera, microphone, contacts, SMS, or precise location.
              </li>
            </ul>
          </section>

          <section aria-labelledby="sec-use">
            <h2 id="sec-use" className="text-xl font-bold font-display text-[#242426] mb-2">
              6. How Information Is Used
            </h2>
            <p className="mb-2">Information received through direct enquiries or technical delivery is used solely to:</p>
            <ul className="list-disc pl-5 space-y-1.5">
              <li>Respond to wholesale and retail product, pricing, availability, and dispatch enquiries.</li>
              <li>Communicate with you regarding orders or store visits initiated by you.</li>
              <li>Operate, deliver, and secure our website and Android application.</li>
            </ul>
          </section>

          <section aria-labelledby="sec-thirdparty">
            <h2 id="sec-thirdparty" className="text-xl font-bold font-display text-[#242426] mb-2">
              7. WhatsApp Enquiries and Third-Party Services
            </h2>
            <p className="mb-2">
              Our platform interacts with the following external services, each governed by its own privacy policy:
            </p>
            <ul className="list-disc pl-5 space-y-2">
              <li>
                <strong>WhatsApp (Meta Platforms):</strong> Clicking any WhatsApp enquiry button opens a chat via <code className="text-xs bg-[#F3EFE8] px-1 py-0.5 rounded border border-[#E3DED6]">wa.me</code> inside WhatsApp. Your WhatsApp profile, phone number, and messages are processed by WhatsApp under its own Privacy Policy and Terms of Service.
              </li>
              <li>
                <strong>Vercel (Website Hosting):</strong> Hosts and serves the Next.js application and processes standard HTTP request logs.
              </li>
              <li>
                <strong>Cloudinary (Media Delivery):</strong> Hosts public product and brand images displayed in our catalogue. When your browser loads catalogue images, your device makes standard image requests to Cloudinary&apos;s CDN.
              </li>
              <li>
                <strong>Google Maps:</strong> Location and direction links open Google Maps externally when clicked.
              </li>
            </ul>
            <p className="mt-2">
              We do not integrate third-party advertising networks, social media tracking pixels, or behavioral analytics SDKs.
            </p>
          </section>

          <section aria-labelledby="sec-sharing">
            <h2 id="sec-sharing" className="text-xl font-bold font-display text-[#242426] mb-2">
              8. Data Sharing and Disclosure
            </h2>
            <p>
              We do not sell, rent, or trade customer contact details or enquiry information to third parties for marketing. Information may only be processed by infrastructure providers required to operate the service (such as Vercel and Cloudinary), shared with external communication services you choose to open (such as WhatsApp), or disclosed if required by applicable Indian law or valid legal process.
            </p>
          </section>

          <section aria-labelledby="sec-retention">
            <h2 id="sec-retention" className="text-xl font-bold font-display text-[#242426] mb-2">
              9. Data Storage and Retention
            </h2>
            <p>
              The website database stores only store catalogue data (products, categories, brands, and image metadata) and authorized administrator accounts—not public customer enquiry forms. Enquiries you send to our WhatsApp number, phone, or email are retained on our business communication devices/accounts only for as long as necessary to respond to your enquiry, maintain ongoing trade correspondence, or comply with applicable legal obligations.
            </p>
          </section>

          <section aria-labelledby="sec-security">
            <h2 id="sec-security" className="text-xl font-bold font-display text-[#242426] mb-2">
              10. Data Security
            </h2>
            <p>
              We serve our website and Android Trusted Web Activity exclusively over HTTPS (TLS encryption with HSTS), restrict administrative routes with authenticated HTTP-only session cookies, and avoid collecting sensitive payment or account data on the public storefront. While we apply reasonable safeguards appropriate to our operations, no method of internet transmission or electronic storage is completely immune from risk.
            </p>
          </section>

          <section aria-labelledby="sec-rights">
            <h2 id="sec-rights" className="text-xl font-bold font-display text-[#242426] mb-2">
              11. Customer Rights and Requests
            </h2>
            <p>
              If you have contacted Jay Shankar Readymade Store by WhatsApp, phone, or email and wish to review, update, or request deletion of enquiry correspondence held on our business devices/inbox, please contact us at{" "}
              <a href="mailto:jayshankarstore.shahdol@gmail.com" className="text-[#985E35] underline underline-offset-2 hover:text-[#242426]">
                jayshankarstore.shahdol@gmail.com
              </a>{" "}
              or{" "}
              <a href="tel:+917000766562" className="text-[#985E35] underline underline-offset-2 hover:text-[#242426]">
                +91 7000766562
              </a>
              . Note that we cannot delete messages stored on your own device or on WhatsApp/Meta servers outside our control.
            </p>
          </section>

          <section aria-labelledby="sec-children">
            <h2 id="sec-children" className="text-xl font-bold font-display text-[#242426] mb-2">
              12. Children&apos;s Privacy
            </h2>
            <p>
              Our website and Android application are intended for wholesale buyers, retailers, and adult shoppers. We do not knowingly collect personal information from individuals under 18 years of age. If you believe a minor has shared personal contact details with us, please contact us so we can remove that correspondence from our business records.
            </p>
          </section>

          <section aria-labelledby="sec-links">
            <h2 id="sec-links" className="text-xl font-bold font-display text-[#242426] mb-2">
              13. External Links
            </h2>
            <p>
              Our website and app include links to external services such as WhatsApp and Google Maps. We are not responsible for the privacy practices or content of those third-party websites or applications, and we encourage you to review their respective privacy policies.
            </p>
          </section>

          <section aria-labelledby="sec-changes">
            <h2 id="sec-changes" className="text-xl font-bold font-display text-[#242426] mb-2">
              14. Changes to This Privacy Policy
            </h2>
            <p>
              We may update this Privacy Policy from time to time to reflect operational, technical, or legal updates. Any changes will be published on this page with an updated Effective Date.
            </p>
          </section>

          <section aria-labelledby="sec-contact">
            <h2 id="sec-contact" className="text-xl font-bold font-display text-[#242426] mb-3">
              15. Contact Details for Privacy-Related Questions
            </h2>
            <div className="bg-[#242426] text-[#F3EFE8] rounded-2xl p-6 space-y-3 border border-[#39383B]">
              <p className="font-display text-lg font-bold text-white">
                Jay Shankar Readymade Store
              </p>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-sm text-[#D8C9B7]">
                <p className="flex items-center gap-2">
                  <MapPin size={15} className="text-[#B77B50] shrink-0" aria-hidden="true" />
                  <span>Shahdol, Madhya Pradesh, India</span>
                </p>
                <p className="flex items-center gap-2">
                  <Phone size={15} className="text-[#B77B50] shrink-0" aria-hidden="true" />
                  <a href="tel:+917000766562" className="hover:text-white underline underline-offset-2">
                    +91 7000766562
                  </a>
                </p>
                <p className="flex items-center gap-2">
                  <Mail size={15} className="text-[#B77B50] shrink-0" aria-hidden="true" />
                  <a
                    href="mailto:jayshankarstore.shahdol@gmail.com"
                    className="hover:text-white underline underline-offset-2 break-all"
                  >
                    jayshankarstore.shahdol@gmail.com
                  </a>
                </p>
                <p className="flex items-center gap-2">
                  <Globe size={15} className="text-[#B77B50] shrink-0" aria-hidden="true" />
                  <a
                    href="https://jay-shankar-store.vercel.app/"
                    className="hover:text-white underline underline-offset-2 break-all"
                  >
                    https://jay-shankar-store.vercel.app/
                  </a>
                </p>
              </div>
              <div className="pt-2 flex flex-wrap gap-3">
                <a
                  href={whatsappUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-2 px-4 py-2 bg-[#25D366] hover:bg-[#128C7E] text-white text-xs font-bold rounded-xl transition-colors"
                >
                  <span>WhatsApp Support</span>
                  <ExternalLink size={13} aria-hidden="true" />
                </a>
                <Link
                  href="/contact"
                  className="inline-flex items-center gap-2 px-4 py-2 bg-[#39383B] hover:bg-[#4A484C] text-white text-xs font-semibold rounded-xl border border-[#B77B50]/40 transition-colors"
                >
                  <span>Contact Page</span>
                </Link>
              </div>
            </div>
          </section>
        </article>
      </div>

      <StickyWhatsApp />
    </div>
  );
}
