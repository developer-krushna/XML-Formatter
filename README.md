# XML Reformatter Features

The `XMLReformatter` is a specialized utility designed to provide clean, idiomatic formatting for Android XML files. It balances readability for complex layouts with compactness for resource files.

## Core Capabilities

### 1. Smart Attribute Wrapping
The formatter automatically manages attribute placement based on the tag type and attribute count:
- **Layout Tags**: For tags with 2 or more attributes (common in layouts or manifests), attributes are wrapped to new lines and indented for maximum scannability.
- **Resource Tags**: Tags like `<style>` are treated as special cases, keeping attributes like `name` and `parent` on a single line to maintain the standard "values" file look.
- **Single Attribute**: Tags with only one attribute generally stay on a single line.

### 2. Simple Tag Compacting (Values Optimization)
One of the key features is the "Simple Tag" detection. Tags that contain only text content (no nested elements) are formatted into a single block:
- **Input**:
  ```xml
  <color name="primary">
      #FF0000
  </color>
  ```
- **Formatted**:
  ```xml
  <color name="primary">#FF0000</color>
  ```
This is applied to `<item>`, `<color>`, `<string>`, `<dimen>`, and other similar resource tags.

### 3. Professional Spacing
- **Self-Closing Tags**: Ensures a standard space before the closing slash (e.g., `<item ... />`).
- **Indentation Guides**: Perfectly aligns open and close tags, making the document structure easy to follow.

### 4. Customizable Indentation
- **Tabs vs. Spaces**: Detects whether the user prefers `\t` or spaces.
- **Tab Size**: Dynamically adjusts the number of spaces used for each indentation level based on your editor's tab size setting.

### 5. Document Preservation
- **XML Declaration**: Detects and preserves the `<?xml version="1.0" ... ?>` header.
- **Comments**: Correctly indents XML comments (`<!-- ... -->`) while keeping them associated with their relevant tags.
- **Validation**: Includes a built-in safety check to ensure the XML is syntactically valid before attempting to reformat, preventing data loss in case of broken tags.
