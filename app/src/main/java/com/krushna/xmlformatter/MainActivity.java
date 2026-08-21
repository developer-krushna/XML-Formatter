package com.krushna.xmlformatter;

import android.app.Activity;
import android.os.Bundle;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText inputXml;
    private EditText outputXml;
    private EditText indentSizeField;
    private TextView statusText;

    private XMLFormatter formatter = new XMLFormatter();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        inputXml = (EditText) findViewById(R.id.inputXml);
        outputXml = (EditText) findViewById(R.id.outputXml);
        indentSizeField = (EditText) findViewById(R.id.indentSizeField);
        statusText = (TextView) findViewById(R.id.statusText);

        Button formatButton = (Button) findViewById(R.id.formatButton);
        Button copyButton = (Button) findViewById(R.id.copyButton);
        Button clearButton = (Button) findViewById(R.id.clearButton);

        formatButton.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					formatXml();
				}
			});

        copyButton.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					copyOutputToClipboard();
				}
			});

        clearButton.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					clearFields();
				}
			});
    }

    private void formatXml() {
        String rawXml = inputXml.getText().toString();

        if (rawXml.trim().isEmpty()) {
            statusText.setText(R.string.status_empty_input);
            return;
        }

        int indentSize = parseIndentSize();
        formatter.setIndentation(indentSize);

        if (!formatter.isValidXml(rawXml)) {
            outputXml.setText("");
            statusText.setText(R.string.status_invalid_xml);
            return;
        }

        try {
            String formatted = formatter.format(rawXml);

            outputXml.setText(formatted);
            statusText.setText(R.string.status_success);

        } catch (Exception e) {
            outputXml.setText("");
            statusText.setText(
                getString(R.string.status_error, e.getMessage())
            );
        }
    }

    private int parseIndentSize() {
        String raw = indentSizeField.getText().toString().trim();

        if (raw.length() == 0) {
            return 4;
        }

        try {
            int value = Integer.parseInt(raw);

            if (value > 0) {
                return value;
            }

            return 4;

        } catch (NumberFormatException e) {
            return 4;
        }
    }

    private void copyOutputToClipboard() {
        String text = outputXml.getText().toString();

        if (text.length() == 0) {
            Toast.makeText(
                this,
                R.string.toast_nothing_to_copy,
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        ClipboardManager clipboard =
            (ClipboardManager) getSystemService(
			Context.CLIPBOARD_SERVICE
		);

        ClipData clip = ClipData.newPlainText(
            "Formatted XML",
            text
        );

        clipboard.setPrimaryClip(clip);

        Toast.makeText(
            this,
            R.string.toast_copied,
            Toast.LENGTH_SHORT
        ).show();
    }

    private void clearFields() {
        inputXml.setText("");
        outputXml.setText("");
        statusText.setText("");
    }
}
