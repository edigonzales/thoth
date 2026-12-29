<#import "layout.ftl" as layout>
<@layout.page pageTitle=messages.search searchPage=true>
<section class="search-results-page">
  <h1>${messages.search?html}</h1>
  <p id="search-query" class="teaser"></p>
  <div id="search-results" aria-live="polite"></div>
</section>
</@layout.page>
