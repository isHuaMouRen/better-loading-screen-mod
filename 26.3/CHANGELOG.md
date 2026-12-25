# Change log

## 1.5.0+26.3

* Project structure completely refactored to support the synchronization of multiple versions.

## 1.4.4+26.3

### Updates

* Refactored page layout using **Gridium** for better clarity
* Updated Fabric Loader requirement to `0.20.1`
* Bundled Gridium within the JAR archive

### Changes

* Errors during configuration read/write operations are now logged instead of being silently ignored
* Adjusted progress bar height and fine-tuned margins for various elements

### Removals

* Removed configuration option: `Animation Play Interval`
* Removed configuration option: `Animation Type`
* Removed configuration option: `Vanilla Chunk Loading Animation`

## 1.4.3+26.3

* Added configuration option: `Draw Vanilla Loading Animation` (allows the vanilla chunk loading animation to be displayed above the "LOADING" text)
* Removed configuration option: `Draw Background`
* Percentage text now displays two decimal places
* The "Saving world..." message shown when exiting a world now features a new animation
