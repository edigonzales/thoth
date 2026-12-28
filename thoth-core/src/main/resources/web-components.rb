require 'asciidoctor/extensions'
require 'cgi'
# Lookahead can pop the include before the last macro in it is parsed.
# Keep the origin on the reader, keyed by the unmodified line object.
module ThothComponentOrigins
  attr_reader :component_directory

  def process_line(line)
    if line.start_with?('web-component::')
      (@origins ||= {}.compare_by_identity)[line] ||= dir
    end
    super
  end

  def shift
    line = super
    @component_directory = @origins[line] if @origins && @origins.key?(line)
    line
  end
end

Asciidoctor::Extensions.register do
  preprocessor do
    process do |doc, reader|
      reader.extend ThothComponentOrigins if doc.attr? 'thoth-components'
      reader
    end
  end
  block_macro :"web-component" do
    process do |parent, target, attrs|
      doc = parent.document
      next unless doc.attr? 'thoth-components'
      raise "Invalid element #{target}" unless target.match?(/\A[a-z][a-z0-9]*-[a-z0-9-]+\z/)
      dir = doc.reader.component_directory || doc.base_dir
      prefix = dir == doc.base_dir ? "" : dir.delete_prefix(doc.base_dir + "/")
      options = attrs.map do |key, value|
        raise "Reserved attribute" if key == "data-thoth-component"
        raise "Invalid attribute #{key}" unless key.to_s.match?(/\A(src|label|title|data-[a-z0-9-]+|aria-[a-z0-9-]+)\z/)
        value = "#{prefix}/#{value}" if key == 'src' && !prefix.empty? && prefix != '.'
        %(#{key}="#{CGI.escapeHTML(value.to_s)}")
      end
      create_pass_block parent, %(<#{target} data-thoth-component="#{CGI.escapeHTML(prefix)}" #{options.join ' '}></#{target}>), {}, subs: nil
    end
  end
end
